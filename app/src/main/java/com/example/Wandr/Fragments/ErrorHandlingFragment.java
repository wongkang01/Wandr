package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.API.API;
import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Adapters.VideoAdapter;
import com.example.Wandr.Models.VideoItem;
import com.example.Wandr.R;
import com.example.Wandr.Utils.Container;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ErrorHandlingFragment extends Fragment {
    private static final String TAG = "ErrorHandlingFragment";
    private static final String KEY_TAB_POSITION = "tab_position";
    private static final String KEY_CURRENT_POSITION = "current_position";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        EdgeToEdge.enable(getActivity());
        View view = inflater.inflate(R.layout.fragment_error_handling, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EdgeToEdge.enable(getActivity());
        Log.d(TAG, "onViewCreated called");
    }
}