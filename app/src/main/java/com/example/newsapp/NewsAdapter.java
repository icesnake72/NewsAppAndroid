//package com.example.newsapp;
//
//import android.view.View;
//import android.view.ViewGroup;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {
//
//    private ViewHolder holder;
//    private int position;
//
//    @Override
//    public void onBindViewHolder(@NonNull NewsAdapter.ViewHolder holder, int position) {
//        this.holder = holder;
//        this.position = position;
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        return null;
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//
//    }
//
//    @Override
//    public int getItemCount() {
//        return 0;
//    }
//
//
//    public static class ViewHolder extends RecyclerView.ViewHolder {
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//        }
//    }
//}

package com.example.newsapp;

import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
// DTO 패키지 경로에 맞춰 import
import com.example.newsapp.ArticleDto;
import com.example.newsapp.SourceDto;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {
    private final List<ArticleDto> items = new ArrayList<>();

    private OnItemClickListener listener;
    private OnPublisherClickListener publisherClickListener;


    public interface OnPublisherClickListener {
        void onPublisherClick(String publisher, int position);
    }

    public void setOnPublisherClickListener(OnPublisherClickListener l) {
        this.publisherClickListener = l;
    }

    public interface OnItemClickListener {
        void onItemClick(ArticleDto item, int position);
    }


    public NewsAdapter() {
        setHasStableIds(true);
    }

    public NewsAdapter(List<ArticleDto> initial) {
        this();
        if (initial != null) items.addAll(initial);
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    public void submitList(List<ArticleDto> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        // URL 또는 (제목+발행시각) 기반 해시로 안정 ID 부여
        ArticleDto a = items.get(position);
        String key = (a.getUrl() != null ? a.getUrl() : "") + "|" + (a.getPublishedAt() != null ? a.getPublishedAt() : "");
        return key.hashCode();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.news_view, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ArticleDto a = items.get(position);

        // 썸네일
        Glide.with(h.itemView)
                .load(a.getUrlToImage())
                .placeholder(R.drawable.ic_news)
                .error(R.drawable.ic_news)
                .centerCrop()
                .into(h.ivThumb);

        // 타이틀/요약
        h.tvTitle.setText(s(a.getTitle()));
        h.tvSummary.setText(s(a.getDescription()));

        // 발행처(버튼)
        String publisher = (a.getSource() != null && a.getSource().name != null) ? a.getSource().name : "";
        if (isEmpty(publisher)) {
            h.btnPublisher.setVisibility(View.GONE);
        } else {
            h.btnPublisher.setVisibility(View.VISIBLE);
            h.btnPublisher.setText(publisher);
            // 필요하면 클릭 콜백
            h.btnPublisher.setOnClickListener(v -> {
                if (publisherClickListener != null) {
                    publisherClickListener.onPublisherClick(publisher, h.getBindingAdapterPosition());
                }
            });
        }

        // Author
        String author = s(a.getAuthor());
        if (isEmpty(author)) {
            h.tvAuthor.setVisibility(View.GONE);
        } else {
            h.tvAuthor.setVisibility(View.VISIBLE);
            h.tvAuthor.setText(author);
        }

        // PublishedAt
        String time = null; // 기존 유틸 그대로 사용
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            time = formatIsoToLocal(a.getPublishedAt());
        }
        if (isEmpty(time)) {
            h.tvPublishedAt.setVisibility(View.GONE);
        } else {
            h.tvPublishedAt.setVisibility(View.VISIBLE);
            h.tvPublishedAt.setText(time);
        }

        // 전체 아이템 클릭 콜백 (있다면)
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(a, h.getBindingAdapterPosition());
        });
    }


    @Override
    public int getItemCount() {
        return items.size();
    }

    /* ---------- ViewHolder ---------- */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvTitle, tvSummary;
        com.google.android.material.button.MaterialButton btnPublisher;
        TextView tvAuthor, tvPublishedAt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb       = itemView.findViewById(R.id.ivNewsThumb);
            tvTitle       = itemView.findViewById(R.id.tvTitle);
            tvSummary     = itemView.findViewById(R.id.tvSummary);
            btnPublisher  = itemView.findViewById(R.id.btnPublisher);
            tvAuthor      = itemView.findViewById(R.id.tvAuthor);
            tvPublishedAt = itemView.findViewById(R.id.tvPublishedAt);
        }
    }

    /* ---------- 유틸 ---------- */
    private static String s(String v) { return v == null ? "" : v; }

    private static String joinMeta(String publisher, String author, String time) {
        StringBuilder sb = new StringBuilder();
        if (!isEmpty(publisher)) sb.append(publisher);
        if (!isEmpty(author)) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(author);
        }
        if (!isEmpty(time)) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(time);
        }
        return sb.toString();
    }

    private static boolean isEmpty(String v) { return v == null || v.isEmpty(); }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private static String formatIsoToLocal(String isoUtc) {
        try {
            if (isEmpty(isoUtc)) return "";
            DateTimeFormatter out = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return Instant.parse(isoUtc)
                    .atZone(ZoneId.systemDefault())
                    .format(out);
        } catch (Exception e) {
            return isoUtc; // 파싱 실패 시 원문 유지
        }
    }
}
