package com.cqu.news.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/** 采集完成事件：用于触发词频重建等后续处理，降低模块耦合。 */
@Getter
public class CrawlCompletedEvent extends ApplicationEvent {
    private final int totalNew;

    public CrawlCompletedEvent(Object source, int totalNew) {
        super(source);
        this.totalNew = totalNew;
    }
}
