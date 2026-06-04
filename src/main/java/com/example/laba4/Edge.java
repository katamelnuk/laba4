package com.example.laba4;

public class Edge {
    private final String targetNode;
    private final int weight;
    private final String transport;

    public Edge(String targetNode, int weight, String transport) {
        this.targetNode = targetNode;
        this.weight = weight;
        this.transport = transport;
    }

    public String getTargetNode() {
        return targetNode;
    }

    public int getWeight() {
        return weight;
    }

    public String getTransport() {
        return transport;
    }
}