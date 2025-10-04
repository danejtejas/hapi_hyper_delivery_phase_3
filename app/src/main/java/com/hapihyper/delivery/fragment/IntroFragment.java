package com.hapihyper.delivery.fragment;

import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.androidquery.AQuery;
import com.hapihyper.delivery.R;

public class IntroFragment extends Fragment {

    ImageView imageView;
    TextView textTitle, textDesc;
    String introImage, introTitle, introDesc;
    AQuery aq;

    public static IntroFragment newInstance(String introImage, String introTitle, String introDesc) {
        IntroFragment pane = new IntroFragment();
        Bundle args = new Bundle();
        args.putString("introImage", introImage);
        args.putString("introTitle", introTitle);
        args.putString("introDesc", introDesc);
        pane.setArguments(args);
        return pane;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_intro, container, false);
        imageView = rootView.findViewById(R.id.image_intro);
        textTitle = rootView.findViewById(R.id.text);
        textDesc = rootView.findViewById(R.id.textDesc);
        aq = new AQuery(requireActivity());
        if (getArguments() != null) {
            introTitle = getArguments().getString("introTitle");
            introDesc = getArguments().getString("introDesc");
            introImage = getArguments().getString("introImage");
        }
        aq.id(imageView).image(introImage);
        textTitle.setText(introTitle);
        textDesc.setText(Html.fromHtml(introDesc));
        return rootView;
    }
}
