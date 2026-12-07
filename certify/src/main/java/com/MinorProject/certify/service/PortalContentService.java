package com.MinorProject.certify.service;

import com.MinorProject.certify.Model.NewsItem;
import com.MinorProject.certify.Model.PortalEvent;
import com.MinorProject.certify.Repository.EventRepo;
import com.MinorProject.certify.Repository.NewsRepo;
import com.MinorProject.certify.view.EventView;
import com.MinorProject.certify.view.NewsView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Events and company news shown on the candidate home page (managed by the admin). */
@Service
public class PortalContentService {

    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    @Autowired
    private EventRepo eventRepo;
    @Autowired
    private NewsRepo newsRepo;

    /** Events from today onwards (for candidates). */
    public List<EventView> upcomingEvents() {
        return toViews(eventRepo.findByEventDateGreaterThanEqualOrderByEventDateAsc(LocalDate.now()));
    }

    /** Every event, newest first (for the admin page). */
    public List<EventView> allEvents() {
        return toViews(eventRepo.findAllByOrderByEventDateDesc());
    }

    public List<NewsView> allNews() {
        List<NewsView> views = new ArrayList<>();
        for (NewsItem item : newsRepo.findAllByOrderByPublishedOnDescIdDesc()) {
            views.add(new NewsView(item.getId(), item.getTag(), FULL_DATE.format(item.getPublishedOn()),
                    item.getTitle(), item.getText()));
        }
        return views;
    }

    public void addEvent(String title, String mode, LocalDate date, String time) {
        if (title == null || title.isBlank() || date == null) {
            throw new IllegalArgumentException("Enter the event title and date.");
        }
        PortalEvent event = new PortalEvent();
        event.setTitle(title.trim());
        event.setMode(mode == null || mode.isBlank() ? "Online" : mode.trim());
        event.setEventDate(date);
        event.setEventTime(time == null ? "" : time.trim());
        eventRepo.save(event);
    }

    public void deleteEvent(int id) {
        eventRepo.deleteById(id);
    }

    public void addNews(String tag, String title, String text) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Enter the news headline.");
        }
        NewsItem item = new NewsItem();
        item.setTag(tag == null || tag.isBlank() ? "News" : tag.trim());
        item.setTitle(title.trim());
        item.setText(text == null ? "" : (text.length() > 1000 ? text.substring(0, 1000) : text.trim()));
        item.setPublishedOn(LocalDate.now());
        newsRepo.save(item);
    }

    public void deleteNews(int id) {
        newsRepo.deleteById(id);
    }

    public long countEvents() {
        return eventRepo.count();
    }

    private List<EventView> toViews(List<PortalEvent> events) {
        List<EventView> views = new ArrayList<>();
        for (PortalEvent e : events) {
            views.add(new EventView(e.getId(),
                    e.getEventDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase(),
                    e.getEventDate().getDayOfMonth(),
                    FULL_DATE.format(e.getEventDate()),
                    e.getTitle(), e.getMode(), e.getEventTime()));
        }
        return views;
    }
}
