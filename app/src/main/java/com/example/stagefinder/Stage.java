package com.example.stagefinder;

import com.google.android.gms.maps.model.LatLng;
import java.util.List;

public class Stage {
    private String name;
    private List<String> routes;
    private LatLng location;

    public Stage(String name, List<String> routes, LatLng location) {
        this.name = name;
        this.routes = routes;
        this.location = location;
    }
    public String getName(){
        return name;
    }
    public List<String> getRoutes(){
        return routes;
    }
    public LatLng getLocation(){
        return location;
    }
}
