package edu.uiuc.cs427app.model;

public class City {
    private String Key;
    private String LocalizedName;
    private GeoPosition GeoPosition;

    // Getter and Setter methods
    public String getKey() {
        return Key;
    }

    public void setKey(String key) {
        Key = key;
    }

    public String getLocalizedName() {
        return LocalizedName;
    }

    public void setLocalizedName(String localizedName) {
        LocalizedName = localizedName;
    }

    public GeoPosition getGeoPosition() {
        return GeoPosition;
    }

    public void setGeoPosition(GeoPosition geoPosition) {
        GeoPosition = geoPosition;
    }

    public class GeoPosition {
        private double Latitude;
        private double Longitude;

        // Getters and setters
        public double getLatitude() {
            return Latitude;
        }

        public void setLatitude(double latitude) {
            Latitude = latitude;
        }

        public double getLongitude() {
            return Longitude;
        }

        public void setLongitude(double longitude) {
            Longitude = longitude;
        }
    }
}