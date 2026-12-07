package com.MinorProject.certify.view;

import lombok.AllArgsConstructor;
import lombok.Data;

/** One box of the progress tracker on the candidate home page. */
@Data
@AllArgsConstructor
public class StepView {
    private String title;
    private String text;
    private boolean done;
}
