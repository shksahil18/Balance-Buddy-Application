//package com.example.demo_company;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.widget.SearchView;
//
//import android.annotation.SuppressLint;
//import android.os.Bundle;
//import android.widget.ArrayAdapter;
//import android.widget.ListView;
//import android.widget.Toast;
//
//import java.util.ArrayList;
//
//public class SearchActivity extends AppCompatActivity {
//
//    SearchView searchView;
//    ListView listView;
//    ArrayList<String> list;
//    String[] listdata={"Java","php",".net","sql","android","paython","c","c++"};
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_search);
//
//        searchView=findViewById(R.id.search);
//        listView=findViewById(R.id.searchdata);
//
//        list= new ArrayList<>();
//        list.add("abc");
//        list.add("banana");
//        list.add("orange");
//        list.add("mango");
//        list.add("java");
//        list.add("php");
//        list.add("kiwi");
//        list.add("chiku");
//        list.add("c");
//
//
//        ArrayAdapter arrayAdapter=new ArrayAdapter(this, android.R.layout.simple_list_item_1,list);
//
//        listView.setAdapter(arrayAdapter);
//
//        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
//            @Override
//            public boolean onQueryTextSubmit(String query) {
//                if(list.contains(query)){
//                    arrayAdapter.getFilter().filter(query);
//                }else{
//                    Toast.makeText(SearchActivity.this, "No Match found",Toast.LENGTH_LONG).show();
//                }
//
//                return false;
//            }
//
//            @Override
//            public boolean onQueryTextChange(String newText) {
//                arrayAdapter.getFilter().filter(newText);
//                return false;
//            }
//        });
//    }
//}