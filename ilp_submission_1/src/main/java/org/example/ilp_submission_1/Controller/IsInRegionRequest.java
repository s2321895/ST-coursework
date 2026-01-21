package org.example.ilp_submission_1.Controller;

import java.util.List;

public class IsInRegionRequest {

    private LngLat position;
    private Region region;

    public LngLat getPosition() {
        return position;
    }

    public void setPosition(LngLat position) {
        this.position = position;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public static class Region {
        private String name;
        private List<LngLat> vertices;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<LngLat> getVertices() {
            return vertices;
        }

        public void setVertices(List<LngLat> vertices) {
            this.vertices = vertices;
        }
    }


}
