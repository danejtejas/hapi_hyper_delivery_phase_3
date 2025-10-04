package com.hapihyper.delivery.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.hapihyper.delivery.BaseFragment;
import com.hapihyper.delivery.R;

public class OnlineFragment extends BaseFragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater
                .inflate(R.layout.fragment_online, container, false);
        return view;
    }

}
