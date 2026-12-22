import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class AuthorHistory {

    private static  final String BASE_URL = "https://jsonmock.hackerrank.com/api";

    private  static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    private  static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    record Page<T>(@JsonProperty("total_pages") int totalPages, List<T> data){}
    record Article(String title, @JsonProperty("story_title") String storyTitle){}
    record User(String about){}


    public static List<String> getAuthorHistory(String author){
        List<String> history = new ArrayList<>();
        String nameUrl = URLEncoder.encode(author, StandardCharsets.UTF_8);

        Page<User> users = get("/article_users?username=" + nameUrl, new TypeReference<>(){});
        for(User user : users.data()){
            if(user.about() != null && !user.about().isBlank()){
                history.add(user.about());
            }
        }

        int page = 1;
        int totalPages;

        do{
            Page<Article> articles = get("/articles?author=" + nameUrl + "&page=" + page, new TypeReference<>() {});
            for(Article article : articles.data()){
                if(article.title() != null && !article.title().isBlank()){
                    history.add(article.title());
                } else if(article.storyTitle() != null && article.storyTitle().isBlank()){
                    history.add(article.storyTitle());
                }
            }
            totalPages = articles.totalPages();
            page++;
        } while(page <= totalPages);

        return history;
    }


    private static <T> T get(String path, TypeReference<T> type){

        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(5))
                .build();
        try{
            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode() != 200){
                throw  new IllegalArgumentException("GET " + path + " returned " + response.statusCode());
            }
            return MAPPER.readValue(response.body(), type);
        } catch(IOException exp){
            throw new IllegalArgumentException("GET " + path + " failed.", exp);

        } catch (InterruptedException exp){
            throw new IllegalArgumentException("GET " + path + " interrupted.", exp);
        }
    }




    public static void main(String[] args){

        getAuthorHistory("epaga").forEach(System.out::println);


    }





}
