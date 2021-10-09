package vip.bitcove.nexus.core.dto;

import lombok.Getter;

@Getter
public class Topic {

    String topic;

    public Topic(String topic) {
        this.topic = topic;
    }

    public static Topic stickTopic(String symbol, long scale) {
        return new Topic(String.format("stick-%s-%d", symbol, scale));
    }

    public static Topic tradeTopic(String symbol) {
        return new Topic(String.format("trade-%s", symbol));
    }

    public static Topic depthTopic(String symbol, int level) {
        return new Topic(String.format("depth-%s-%d", symbol, level));
    }
}
