package com.MinorProject.certify.view;

import lombok.AllArgsConstructor;
import lombok.Data;

/** A news item prepared for display. */
@Data
@AllArgsConstructor
public class NewsView {
    private Integer id;
    private String tag;
    private String dateText;
    private String title;
    private String text;
}
