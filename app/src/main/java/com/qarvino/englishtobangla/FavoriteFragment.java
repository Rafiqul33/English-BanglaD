package com.qarvino.englishtobangla;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class FavoriteFragment extends Fragment {
    ListView listView;
    DatabaseHelper databaseHelper;
    ArrayList<HashMap<String,String>> arrayList = new ArrayList<>();
    HashMap<String,String> hashMap;
    FavoriteAdapter favoriteAdapter;
    TextToSpeech textToSpeech;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View myView = inflater.inflate(R.layout.fragment_favorite, container, false);

        listView = myView.findViewById(R.id.listView);
        databaseHelper = new DatabaseHelper(getActivity());

        // Adapter শুধু একবার create করা হচ্ছে
        favoriteAdapter = new FavoriteAdapter();
        listView.setAdapter(favoriteAdapter);

        // Text-to-Speech
        textToSpeech = new TextToSpeech(getActivity(), status -> {
            if(status == TextToSpeech.SUCCESS){
                textToSpeech.setLanguage(Locale.forLanguageTag("bn_BD"));
                textToSpeech.setSpeechRate(1.0f);
                textToSpeech.setPitch(1.0f);
            }
        });

        loadFavorites();

        return myView;
    }

    private void loadFavorites() {
        Cursor cursor = databaseHelper.getAllFavorites();

        // পুরনো ডাটা clear
        arrayList.clear();

        if(cursor != null && cursor.getCount() > 0){
            while(cursor.moveToNext()){
                String word = cursor.getString(cursor.getColumnIndexOrThrow("word"));
                String meaning = cursor.getString(cursor.getColumnIndexOrThrow("meaning"));
                String parts = cursor.getString(cursor.getColumnIndexOrThrow("partsOfSpeech"));
                String example = cursor.getString(cursor.getColumnIndexOrThrow("example"));

                hashMap = new HashMap<>();
                hashMap.put("word", word);
                hashMap.put("meaning", meaning);
                hashMap.put("partsOfSpeech", parts);
                hashMap.put("example", example);

                arrayList.add(hashMap);
            }
        } else {

        }

        // Adapter কে notify করো
        favoriteAdapter.notifyDataSetChanged();
    }

    private class FavoriteAdapter extends BaseAdapter {

        @Override
        public int getCount() { return arrayList.size(); }

        @Override
        public Object getItem(int position) { return null; }

        @Override
        public long getItemId(int position) { return 0; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            LayoutInflater inflater = getLayoutInflater();
            View view = inflater.inflate(R.layout.item_list, parent, false);

            TextView tv_Word = view.findViewById(R.id.tv_Word);
            TextView tv_Meaning = view.findViewById(R.id.tv_Meaning);
            TextView tv_Example = view.findViewById(R.id.tv_Example);
            ImageView iv_Speed = view.findViewById(R.id.iv_Speed);
            ImageView iv_love = view.findViewById(R.id.iv_love);

            hashMap = arrayList.get(position);
            String sword = hashMap.get("word");
            String smeaning = hashMap.get("meaning");
            String sparts = hashMap.get("partsOfSpeech");
            String sexample = hashMap.get("example");

            tv_Word.setText(sword + " (" + sparts + ")");
            tv_Meaning.setText(smeaning);
            tv_Example.setText(sexample);

            iv_Speed.setOnClickListener(v -> textToSpeech.speak(sword, TextToSpeech.QUEUE_FLUSH, null, null));

            // সব favorite লাল দেখাবে
            iv_love.setImageResource(R.drawable.favorite_red);

            iv_love.setOnClickListener(v -> {
                databaseHelper.removeFavorite(sword);
                loadFavorites(); // সবসময় UI update
            });

            return view;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    @Override
    public void onDestroy() {
        if(textToSpeech != null){
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}