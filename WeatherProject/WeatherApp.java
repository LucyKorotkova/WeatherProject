import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

public class WeatherApp {

    private static final String API_KEY = "fc602028-6d81-45e9-ae59-8fbd629e23ac";

    private static final double LATITUDE = 52.37125;
    private static final double LONGITUDE = 4.89388;

    private static final int LIMIT_DAYS = 3;

    public static void main(String[] args) throws IOException, InterruptedException {

        String url = String.format(
            "https://api.weather.yandex.ru/v2/forecast?lat=52.37125&lon=4.89388",
            LATITUDE, LONGITUDE, LIMIT_DAYS
        );

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("X-Yandex-Weather-Key", API_KEY)
            .GET()
            .build();

        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("\n=== Статус ответа: " + response.statusCode() + " ===");

        if (response.statusCode() == 200) {
            String responseBody = response.body();

            System.out.println("\n=== Полный JSON-ответ ===");
            System.out.println(responseBody);


            JSONObject json = new JSONObject(responseBody);

    
            if (json.has("fact")) {
                JSONObject fact = json.getJSONObject("fact");
                int currentTemp = fact.getInt("temp");
                System.out.println("\n🌡 Текущая температура: " + currentTemp + "°C");
            }

            JSONArray forecasts = json.getJSONArray("forecasts");
            int totalTemp = 0;
            int dayCount = 0;

            for (int i = 0; i < Math.min(LIMIT_DAYS, forecasts.length()); i++) {
                JSONObject day = forecasts.getJSONObject(i)
                    .getJSONObject("parts")
                    .getJSONObject("day");

                if (day.has("temp_avg")) {
                    int tempAvg = day.getInt("temp_avg");
                    totalTemp += tempAvg;
                    dayCount++;
                }
            }

            if (dayCount > 0) {
                double averageTemp = (double) totalTemp / dayCount;
                System.out.printf("\n📊 Средняя температура за %d дня(ей): %.2f°C%n", dayCount, averageTemp);
            } else {
                System.out.println("\n⚠️ Не удалось получить данные о средней температуре.");
            }

        } else {
            System.out.println("❌ Ошибка при получении данных от сервера.");
        }
    }
}