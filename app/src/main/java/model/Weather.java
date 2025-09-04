package edu.uiuc.cs427app.model;

public class Weather {

    private String WeatherText;  // Weather condition (Clear, etc.)
    private Temperature Temperature;  // Temperature object (Celsius, Fahrenheit)
    private String LocalObservationDateTime;  // Date and Time of observation
    private int RelativeHumidity;  // Humidity percentage
    private Wind Wind;  // Wind object with direction and speed

    // Getter and Setter methods
    public String getWeatherText() {
        return WeatherText;
    }

    public void setWeatherText(String weatherText) {
        WeatherText = weatherText;
    }

    public Temperature getTemperature() {
        return Temperature;
    }

    public void setTemperature(Temperature temperature) {
        Temperature = temperature;
    }

    public String getLocalObservationDateTime() {
        return LocalObservationDateTime;
    }

    public void setLocalObservationDateTime(String localObservationDateTime) {
        LocalObservationDateTime = localObservationDateTime;
    }

    public int getRelativeHumidity() {
        return RelativeHumidity;
    }

    public void setRelativeHumidity(int relativeHumidity) {
        RelativeHumidity = relativeHumidity;
    }

    public Wind getWind() {
        return Wind;
    }

    public void setWind(Wind wind) {
        Wind = wind;
    }

    // Temperature class
    public static class Temperature {
        private Imperial Imperial;  // Metric (Celsius)

        public Imperial getImperial() {
            return Imperial;
        }

        public void setImperial(Imperial imperial) {
            Imperial = imperial;
        }

        public static class Imperial {
            private float Value;  // Temperature value (in Celsius)

            public float getValue() {
                return Value;
            }

            public void setValue(float value) {
                Value = value;
            }
        }
    }

    // Wind class
    public static class Wind {
        private Direction Direction;  // Wind direction (N, S, E, W)
        private Speed Speed;  // Wind speed (in km/h)

        public Direction getDirection() {
            return Direction;
        }

        public void setDirection(Direction direction) {
            Direction = direction;
        }

        public Speed getSpeed() {
            return Speed;
        }

        public void setSpeed(Speed speed) {
            Speed = speed;
        }

        // Direction class
        public static class Direction {
            private int Degrees;  // Wind direction in degrees
            private String English;  // Wind direction in English (e.g., North)

            public int getDegrees() {
                return Degrees;
            }

            public void setDegrees(int degrees) {
                Degrees = degrees;
            }

            public String getEnglish() {
                return English;
            }

            public void setEnglish(String english) {
                English = english;
            }
        }

        // Speed class
        public static class Speed {
            private Imperial Imperial;  // Speed in km/h

            public Imperial getImperial() {
                return Imperial;
            }

            public void setImperial(Imperial imperial) {
                Imperial = imperial;
            }

            public static class Imperial {
                private float Value;  // Speed value in km/h

                public float getValue() {
                    return Value;
                }

                public void setValue(float value) {
                    Value = value;
                }
            }
        }
    }
}