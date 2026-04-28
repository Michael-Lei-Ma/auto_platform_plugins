package io.metersphere.platform.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.metersphere.platform.domain.*;
import io.metersphere.plugin.exception.MSPluginException;
import io.metersphere.plugin.utils.JSON;
import org.springframework.http.*;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * @author douyunqian
 * @date 2025/3/4
 */
public class ZentaoResulfulClient extends ZentaoClient {

    private static final String GETTOKEN = "/v1/tokens";
    private static final String PROJECTDEMANDS="/v1/projects/%s/stories";
    private static final String RELEASED = "released";
    private static final  String ZENTAOURL= "http://10.255.101.100/zentao/api.php/v1/stories/";
    ///stories/:id
    // 修改需求其他字段
    private static  final String ChangeStory="/v1/stories/%s";
    protected String ENDPOINT;

    protected String USER_NAME;

    protected String PASSWD;

    public ResetFullRequestUrl requestUrl;

    private String token;

    public ZentaoResulfulClient(String url) {
        super(url);
    }

    public void setConfig(ZentaoConfig config) {
        if (config == null) {
            MSPluginException.throwException("config is null");
        }
        USER_NAME = config.getAccount();
        PASSWD = config.getPassword();
        ENDPOINT = config.getUrl();
    }


    {
        requestUrl=new ResetFullRequestUrl();
        requestUrl.setToken(getBaseUrl()+GETTOKEN);
        requestUrl.setProjectDemandsUrl(getBaseUrl()+PROJECTDEMANDS);
        requestUrl.setChangeStory(getBaseUrl()+ChangeStory);
    }

    /**
     /stories/:id
     * @param storyId
     * @return
     */
    public ZentaoStory getStoriyById(String storyId,String name,String password){
        System.out.println("====storyId=="+storyId);
        String  token = this.getToken(name,password);
        String newUrl = ZENTAOURL+storyId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Content-Type", "application/json; charset=UTF-8");
        String jsonStr = "{}"; // 发送空的 JSON 对象
        HttpEntity<String> requestEntity = new HttpEntity<>(jsonStr, headers);
        System.out.println("newUrl====="+newUrl);
        ResponseEntity<String> response = restTemplate.exchange(newUrl, HttpMethod.GET, requestEntity, String.class);
        System.out.println("response====="+response);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        try {
            return objectMapper.readValue(response.getBody(), ZentaoStory.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取项目下的需求列表
     * @param projectId
     * @return
     */
    public String getStories(String projectId,String name,String password){
        String token = this.getToken(name,password);
        requestUrl.getProjectDemandsUrl();
        String newDemandUrl = String.format(requestUrl.getProjectDemandsUrl(), projectId);
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization","Bearer " + token);
        headers.set("Content-Type", "application/json; charset=UTF-8");
        HttpEntity<String> requestEntity = new HttpEntity<>(null, headers);
        System.out.println(newDemandUrl);
        ResponseEntity<String> response = restTemplate.exchange(newDemandUrl, HttpMethod.GET,
                requestEntity, String.class);
        return response.getBody();
    }

    /**
     * 修改禅道需求
     * @param storiesId
     * @param changeStoryKeyWords
     * @return
     */
    public String setStrories(String storiesId, ChangeStoryKeyWords changeStoryKeyWords,String name,String password){
        String token =  this.getToken(name,password);
        System.out.println("token===setStrories====="+token);
        String newUrl= ZENTAOURL+storiesId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization","Bearer " + token);
        headers.set("Content-Type", "application/json; charset=UTF-8");
        String jsonStr=JSON.toJSONString(changeStoryKeyWords);
        HttpEntity<String> requestEntity = new HttpEntity<>(jsonStr, headers);
        ResponseEntity<String> response = restTemplate.exchange(newUrl, HttpMethod.PUT, requestEntity, String.class);
        System.out.println(response.getBody());
        return response.getBody();
    }

    private String getToken(String name,String password){
        String tokenUrl = "http://10.255.101.100/zentao/api.php/v1/tokens";
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("account", name);
        paramMap.put("password", password);
        String jsonBody = JSON.toJSONString(paramMap);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(jsonBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, requestEntity, String.class);
        System.out.println("tokenUrl===="+tokenUrl);
        System.out.println("JSON.parseMap(response.getBody()).get(\"token\")===="+(response.getBody()));
        Map<String, Object> responseMap = JSON.parseMap(response.getBody());
        System.out.println("token========"+responseMap.get("token"));
        return  String.valueOf(responseMap.get("token"));
    }


    /**
     * 同步需求状态到已发布
     * @param ztStoreId
     */
    public void synchronizeDemandStatus(Integer ztStoreId,String name,String password) {
        System.out.println("同步需求状态到已发布====="+ztStoreId);
        String storyId = ztStoreId.toString();
        ZentaoStory story =  getStoriyById(storyId,name,password);
        System.out.println("story====="+story);
        updateStoryStage(storyId,story,name,password);
    }


    /**
     * 获取客户端
     * @return
     */
    public ZentaoResulfulClient getClient(String name,String password){
        ZentaoResulfulClient zentaoResulfulClient=new ZentaoResulfulClient("http://10.255.101.100/zentao/api.php");
        ZentaoConfig zentaoConfig=new ZentaoConfig();
        zentaoConfig.setAccount(name);
        zentaoConfig.setPassword(password);
        zentaoConfig.setUrl("http://10.255.101.100/zentao");
        zentaoResulfulClient.setConfig(zentaoConfig);
        System.out.println(zentaoResulfulClient.getStories("46",name,password));
        return zentaoResulfulClient;
    }

    /**
     * 修改动作
     * @param storyId
     * @param story
     */
    public void updateStoryStage(String storyId,ZentaoStory story,String name,String password){
        ZentaoResulfulClient client = getClient(name,password);
        ChangeStoryKeyWords changeStoryKeyWords=new ChangeStoryKeyWords();
        //changeStoryKeyWords.setKeywords(story.getKeywords());
        changeStoryKeyWords.setPri(story.getPri());
        System.out.println("=========story============"+story.toString());
        changeStoryKeyWords.setEstimate(story.getEstimate());
        changeStoryKeyWords.setSponsor(story.getSponsor());
        changeStoryKeyWords.setReviewer(story.getReviewer());
        // changeStoryKeyWords.setReviewedBy(story.getReviewedBy());
        System.out.println("story.getReviewedBy========="+story.getReviewedBy());
        changeStoryKeyWords.setReleaseType(story.getReleaseType());
        changeStoryKeyWords.setStage(RELEASED);
        System.out.println(client.setStrories(storyId,changeStoryKeyWords,name,password));
    }

//    public static void main(String[] args) {
//
//        ZentaoResulfulClient zentaoResulfulClient=new ZentaoResulfulClient("http://10.255.101.100/zentao/api.php");
//        ZentaoConfig zentaoConfig=new ZentaoConfig();
//        zentaoConfig.setAccount("douyq");
//        zentaoConfig.setPassword("Cbf123456");
//        zentaoConfig.setUrl("http://10.255.101.100/zentao");
//        zentaoResulfulClient.setConfig(zentaoConfig);
//        System.out.println(zentaoResulfulClient.getStories("46"));
//        ChangeStoryKeyWords changeStoryKeyWords=new ChangeStoryKeyWords();
//        changeStoryKeyWords.setKeywords("123");
//        changeStoryKeyWords.setSponsor("1");
//        changeStoryKeyWords.setReleaseType("2");
//        System.out.println(zentaoResulfulClient.setStrories("682",changeStoryKeyWords));
//
//    }

}
