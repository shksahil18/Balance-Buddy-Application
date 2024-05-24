package com.example.khatabuddy.Util;

//import static com.google.protobuf.CodedOutputStream.DEFAULT_BUFFER_SIZE;

import static com.example.demo_company.DataHelper.dbname;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
//import android.util.Log;
import android.util.Pair;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.api.client.http.ByteArrayContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * A utility for performing read/write operations on Drive files via the REST API and opening a
 * file picker UI via Storage Access Framework.
 */
public class DriveServiceHelper {
    private final Executor mExecutor = Executors.newSingleThreadExecutor();
    private final Drive mDriveService;
    Activity activity;

    public DriveServiceHelper(Activity activity, Drive driveService) {
        mDriveService = driveService;
        this.activity = activity;
    }

    /**
     * Creates a text file in the user's My Drive folder and returns its file ID.
     */
    public Task<String> createFile() {
        return Tasks.call(mExecutor, () -> {

            File metadata = new File()
                    .setParents(Collections.singletonList("appDataFolder"))
                    .setMimeType("application/x-sqlite3")
                    .setName("khata_buddy_backup_"+System.currentTimeMillis()+".db");

            ByteArrayContent contentStream = new ByteArrayContent("application/x-sqlite3", readFileToByteArray());
//            ByteArrayContent contentStream = ByteArrayContent.fromString("text/plain", content);

            File googleFile = mDriveService.files().create(metadata, contentStream).setFields("id, name, createdTime").execute();
            if (googleFile == null) {
                throw new IOException("Null result when requesting file creation.");
            }
            return googleFile.getId();
        });
    }

    private byte[] readFileToByteArray(){
        final String inFileName = activity.getDatabasePath(dbname).toString();
        try{
            java.io.File dbFile = new java.io.File(inFileName);
            byte[] bArray = new byte[(int) dbFile.length()];
            FileInputStream fis = new FileInputStream(dbFile);
            fis.read(bArray);
            fis.close();
            return bArray;
        }catch(IOException ioExp){
            ioExp.printStackTrace();
        }
        catch(Exception ioExp){
            ioExp.printStackTrace();
        }
        return new byte[0];
    }

    /**
     * Opens the file identified by {@code fileId} and returns a {@link Pair} of its name and
     * contents.
     */
    public Task<Pair<String, String>> readFile(Context context, String fileId) {
        return Tasks.call(mExecutor, () -> {
            // Retrieve the metadata as a File object.
            File metadata = mDriveService.files().get(fileId).execute();
            String name = metadata.getName();

            // Stream the file contents to a String.

            try{
                java.io.File docsFolder = new java.io.File(context.getFilesDir() + "/DriveBackup");
                if (!docsFolder.exists()) {
                    docsFolder.mkdir();
                }

                java.io.File pdfFile = new java.io.File(docsFolder.getAbsolutePath(), name);
                InputStream is = mDriveService.files().get(fileId).executeMediaAsInputStream();
                copyInputStreamToFile(is, pdfFile);
                return Pair.create(name, pdfFile.getAbsolutePath());
            }
            catch (Exception e)
            {
                e.printStackTrace();
                return Pair.create(name, null);
            }
        });
    }

    /**
     * Updates the file identified by {@code fileId} with the given {@code name} and {@code
     * content}.
     */
    public Task<Void> saveFile(String fileId, String name, String content) {
        return Tasks.call(mExecutor, () -> {
            // Create a File containing any metadata changes.
            File metadata = new File().setName(name);

            // Convert content to an AbstractInputStreamContent instance.
            ByteArrayContent contentStream = ByteArrayContent.fromString("text/plain", content);

            // Update the metadata and contents.
            mDriveService.files().update(fileId, metadata, contentStream).execute();
            return null;
        });
    }

    /**
     * Returns a {@link FileList} containing all the visible files in the user's My Drive.
     *
     * <p>The returned list will only contain files visible to this app, i.e. those which were
     * created by this app. To perform operations on files not created by the app, the project must
     * request Drive Full Scope in the <a href="https://play.google.com/apps/publish">Google
     * Developer's Console</a> and be submitted to Google for verification.</p>
     */
    public Task<FileList> queryFiles() {
        return Tasks.call(mExecutor, new Callable<FileList>() {
            @Override
            public FileList call() throws Exception {
                return mDriveService.files().list()
                        .setFields("files(id, name, createdTime)")
                        .setOrderBy("modifiedTime desc")
                        .setSpaces("appDataFolder").execute();
            }
        });
    }

    /**
     * Returns an {@link Intent} for opening the Storage Access Framework file picker.
     */
    public Intent createFilePickerIntent() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");

        return intent;
    }

    /**
     * Opens the file at the {@code uri} returned by a Storage Access Framework {@link Intent}
     * created by {@link #createFilePickerIntent()} using the given {@code contentResolver}.
     */
    public Task<Pair<String, String>> openFileUsingStorageAccessFramework(
            ContentResolver contentResolver, Uri uri) {
        return Tasks.call(mExecutor, () -> {
            // Retrieve the document's display name from its metadata.
            String name;
            try (Cursor cursor = contentResolver.query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    name = cursor.getString(nameIndex);
                } else {
                    throw new IOException("Empty cursor returned for file.");
                }
            }

            // Read the document's contents as a String.
            String content;
            try (InputStream is = contentResolver.openInputStream(uri);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                StringBuilder stringBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line);
                }
                content = stringBuilder.toString();
            }

            return Pair.create(name, content);
        });
    }

    private static void copyInputStreamToFile(InputStream inputStream, java.io.File file)
            throws IOException {

        // append = false
        try (FileOutputStream outputStream = new FileOutputStream(String.valueOf(file), false)) {
            int read;
            byte[] bytes = new byte[1024];
            while ((read = inputStream.read(bytes)) != -1) {
                outputStream.write(bytes, 0, read);
            }
        }

    }

    public Task<Boolean> deleteFile(String fileId) {
        return Tasks.call(mExecutor, () -> {
            try {
                mDriveService.files().delete(fileId).execute();
                return true;
            } catch (IOException e) {
                return false;
            }
        });
    }

}