package simulator.model;

public class InterCityRoad extends Road {

    InterCityRoad(String id, Junction srcJunc, Junction destJunc, int maxSpeed, int contLimit, int length, Weather weather) {
        super(id, srcJunc, destJunc, maxSpeed, contLimit, length, weather);
    }

    @Override
    void reduceTotalContamination() {
        int reductionFactor;
        switch (weather) {
            case SUNNY:
                reductionFactor = 2;
                break;
            case CLOUDY:
                reductionFactor = 3;
                break;
            case RAINY:
                reductionFactor = 10;
                break;
            case WINDY:
                reductionFactor = 15;
                break;
            case STORM:
                reductionFactor = 20;
                break;
            default:
                reductionFactor = 0;
        }
        totalContamination = (int) ((100 - reductionFactor) * totalContamination / 100.0);
    }

    @Override
    void updateSpeedLimit() {
        if (totalContamination > contaminationLimit) {
            speedLimit = maxSpeed / 2;
        } else {
            speedLimit = maxSpeed;
        }
    }

    @Override
    int calculateVehicleSpeed(Vehicle v) {
        int speed = speedLimit;
        if (weather == Weather.STORM) {
            speed = (speedLimit * 8) / 10;
        }
        return speed;
    }
}
