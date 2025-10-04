package com.hapihyper.delivery.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.fragment.IntroFragment;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.IntroductionObj;
import com.hapihyper.delivery.widget.TextViewRaleway;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import me.relex.circleindicator.CircleIndicator;

public class IntroActivity extends BaseActivity {
    ViewPager pager;
    CircleIndicator circleIndicator;
    TextViewRaleway btnContinue;
    ArrayList<IntroductionObj> listIntroduction;
    LinearLayout bottomView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);
        pager = findViewById(R.id.view_pager);
        circleIndicator = findViewById(R.id.indicator_unselected_background);
        btnContinue = findViewById(R.id.applyButton);
        bottomView = findViewById(R.id.bottomView);
        listIntroduction = new ArrayList<>();
        getIntroduction();

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                preferencesManager.setIntroduction(true);
                gotoActivity(LoginActivity.class);
                finish();
            }
        });
    }

    private void setUpViewPager() {
        bottomView.setVisibility(View.VISIBLE);
        ScreenSlidePagerAdapter pagerAdapter = new ScreenSlidePagerAdapter(getSupportFragmentManager());
        pager.setAdapter(pagerAdapter);
        circleIndicator.setViewPager(pager);
        pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if (position == listIntroduction.size() - 1) {
                    btnContinue.setVisibility(View.VISIBLE);
                } else {
                    btnContinue.setVisibility(View.INVISIBLE);
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    private void getIntroduction() {
        ModelManager.getIntroduction(self, true,
                new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            listIntroduction.addAll(ParseJsonUtil.parseIntroduction(json));
                            setUpViewPager();
                        } else {
                            showToastMessage(ParseJsonUtil.getMessage(json));
                            btnContinue.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onError() {
                        showToastMessage(getResources().getString(
                                R.string.message_have_some_error));
                        btnContinue.setVisibility(View.VISIBLE);
                    }
                });
    }

    private class ScreenSlidePagerAdapter extends FragmentStatePagerAdapter {

        ScreenSlidePagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @NotNull
        @Override
        public Fragment getItem(int position) {
            IntroductionObj obj = listIntroduction.get(position);
            IntroFragment tp;
            tp = IntroFragment.newInstance(obj.getIntroImage(), obj.getIntroTitle(), obj.getIntroDesc());
            return tp;
        }

        @Override
        public int getCount() {
            return listIntroduction.size();
        }
    }

}
