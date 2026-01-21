package org.example.ilp_submission_1.Controller;

// 定义接收起始位置和角度的请求类
public class NextPositionRequest {

    private LngLat start;
    private Double angle;

    public LngLat getStart() {
        return start;
    }

    public void setStart(LngLat start) {
        this.start = start;
    }

    public Double getAngle() {
        return angle;
    }

    public void setAngle(Double angle) {
        this.angle = angle;
    }
}
