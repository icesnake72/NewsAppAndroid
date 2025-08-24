package com.example.newsapp;

import com.google.gson.annotations.SerializedName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsResponseDto {
    @SerializedName("status")       private String status;
    @SerializedName("totalResults") private int totalResults;
    @SerializedName("articles")     private List<ArticleDto> articles;
}
