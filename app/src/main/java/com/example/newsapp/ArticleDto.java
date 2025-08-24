package com.example.newsapp;

import com.google.gson.annotations.SerializedName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDto {
    @SerializedName("source")       private SourceDto source;
    @SerializedName("author")       private String author;
    @SerializedName("title")        private String title;
    @SerializedName("description")  private String description;
    @SerializedName("url")          private String url;
    @SerializedName("urlToImage")   private String urlToImage;
    @SerializedName("publishedAt")  private String publishedAt;
    @SerializedName("content")      private String content;
}
