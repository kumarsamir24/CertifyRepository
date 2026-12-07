package com.MinorProject.certify.view;

import lombok.AllArgsConstructor;
import lombok.Data;

/** An event prepared for display (date already split into month and day). */
@Data
@AllArgsConstructor
public class EventView {
    private Integer id;
    private String month;      // JAN, FEB ...
    private int day;
    private String fullDate;   // 5 Dec 2026
    private String title;
    private String mode;
    private String time;
}
