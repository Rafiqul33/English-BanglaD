package com.qarvino.englishtobangla;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;


public class ScarchFragment extends Fragment {
    EditText search;
    ListView listView;
    DatabaseHelper databaseHelper;

    ArrayList<HashMap<String,String>> arrayList;
    HashMap<String,String>hashMap;
    MyAdapter myAdapter;
    TextToSpeech textToSpeech ;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View myView = inflater.inflate(R.layout.fragment_scarch, container, false);


        search = myView.findViewById(R.id.search);
        listView = myView.findViewById(R.id.listView);
        databaseHelper = new DatabaseHelper(getActivity());
        myAdapter = new MyAdapter();
        textToSpeech =new TextToSpeech(getActivity(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status==TextToSpeech.SUCCESS){
                    textToSpeech.setLanguage(Locale.forLanguageTag("bn_BD"));
                    float speed = 1.0f;
                    float pitch = 1.0f;
                    textToSpeech.setSpeechRate(speed);
                    textToSpeech.setPitch(pitch);
                }
            }
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String sword = search.getText().toString().trim();
                if (!sword.isEmpty()){
                    load_data(databaseHelper.getSearchByData(sword));
                    listView.setVisibility(View.VISIBLE);
                }else {
                    listView.setVisibility(View.GONE);
                }

            }
        });





        load_data(databaseHelper.getAllData());
        return myView;
    }

    public void  load_data(Cursor cursor){
        //Cursor cursor = databaseHelper.getAllData();
//        search.setText(""+databaseHelper.getAllData().getCount());
        if (cursor != null && cursor.getCount()>0){
            arrayList = new ArrayList<>();
            while (cursor.moveToNext()){
                int id = cursor.getInt(0);
                String word = cursor.getString(1);
                String meaning = cursor.getString(2);
                String partsOfSpeech = cursor.getString(3);
                String example = cursor.getString(4);
                hashMap = new HashMap<>();
                hashMap.put("id",""+id);
                hashMap.put("word",""+word);
                hashMap.put("meaning",""+meaning);
                hashMap.put("partsOfSpeech",""+partsOfSpeech);
                hashMap.put("example",""+example);
                arrayList.add(hashMap);
            }
            listView.setAdapter(myAdapter);
        }else {
            arrayList.clear();
            listView.setAdapter(myAdapter);
            listView.setVisibility(View.GONE);
        }
    }

    public class MyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return arrayList.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            LayoutInflater layoutInflater = getLayoutInflater();
            View myView = layoutInflater.inflate(R.layout.item_list,parent,false);
            TextView tv_Word,tv_Meaning,tv_Example;
            tv_Word = myView.findViewById(R.id.tv_Word);
            tv_Meaning = myView.findViewById(R.id.tv_Meaning);
            tv_Example = myView.findViewById(R.id.tv_Example);
            ImageView iv_Speed = myView.findViewById(R.id.iv_Speed);

            hashMap = arrayList.get(position);
            String sid = hashMap.get("id");
            String sword = hashMap.get("word");
            String smeaning = hashMap.get("meaning");
            String spartsOfSpeech = hashMap.get("partsOfSpeech");
            String sexample = hashMap.get("example");

            tv_Word.setText(""+sword+" ("+spartsOfSpeech+")");
            tv_Meaning.setText(""+smeaning);
            tv_Example.setText(""+sexample);

            iv_Speed.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    textToSpeech.speak(sword,TextToSpeech.QUEUE_FLUSH,null,null);
                }
            });

            return myView;
        }
    }

    @Override
    public void onDestroy() {
        if (textToSpeech!=null){
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }



}