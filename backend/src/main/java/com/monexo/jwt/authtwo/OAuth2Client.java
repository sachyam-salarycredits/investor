package com.monexo.jwt.authtwo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.monexo.security.rsa.RSAToken;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
public class OAuth2Client {
    public static void main(String[] args) throws IOException, URISyntaxException, SignatureException, GeneralSecurityException {
    	
    	OAuth2Client oAuth2Client = new OAuth2Client();
        String accessToken = oAuth2Client.getAccessToken();
        System.out.println("Access Token: " + accessToken);
    }
    public String getAccessToken() throws IOException, URISyntaxException, SignatureException, GeneralSecurityException {
    	
    	String PRIVATE_KEY = null;
    	String file_path= getClass().getClassLoader().getResource("Private_key.pem").getPath();
    	//String s2 =null;
		//try {
			//s2 = RSAToken.readFile(file_path);
		//} catch (IOException e) {
			// TODO Auto-generated catch block
			//e.printStackTrace();
		//}
		 //s2 = s2.replace("-----BEGIN PRIVATE KEY-----\n", "");
		 //s2 = s2.replace("-----END PRIVATE KEY-----", "");
		 //System.out.println(s2);
    	
        String JWT_ALGORITHM = "RS256";
        
        String clientId = "0fefb49d-d066-40d7-897e-dbab05b24d18";
        String clientSecret = "46Qq2sSaltJyWmasKwSnJiuR9j8y0QvDwVeRUAiX8hs_monexo1";
        String authUrl = "https://app.uat-opt.idfcfirstbank.com/platform/oauth/oauth2/token";
        String tokenUrl = "https://app.uat-opt.idfcfirstbank.com/platform/oauth/oauth2/token";
        String scope = "emandate-executeEmandate emandate-createEmandate emandate-merchantCheckTxnStatus emandate-validateVPA emandate-merchantPreDebitNotification";
        
        UUID uuid = UUID.randomUUID();
		 String uid = (String) uuid.toString().replace("-", "").subSequence(0, 12);
		 System.out.println(uid);
        
     // Create the JWT header
        Map<String, Object> header = new HashMap<>();
        header.put("alg", "RS256");
        header.put("typ", "JWT");
        header.put("kid", "46Qq2sSaltJyWmasKwSnJiuR9j8y0QvDwVeRUAiX8hs_monexo1");
        
        
        // Create the JWT payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("sub", clientId);
        payload.put("iss", clientId);
        payload.put("jti", "monexo"+ uid);
        payload.put("aud", tokenUrl);
        payload.put("exp", "80540");
        // Create the JWT
        
        String jwt = Jwts.builder()
                .setHeader(header)
                .setClaims(payload)
                .signWith( SignatureAlgorithm.forName(JWT_ALGORITHM),RSAToken.getPrivateKey(file_path))
                .compact();
 
        //String redirectUrl = "https://example.com/oauth2/callback";
        HttpClient httpClient = HttpClients.createDefault();
        URIBuilder builder = new URIBuilder(authUrl);
        //builder.addParameter("client_id", clientId);
        //builder.addParameter("redirect_uri", redirectUrl);
        //builder.addParameter("scope", scope);
        //builder.addParameter("response_type", "code");
        HttpPost httpPost = new HttpPost(tokenUrl);
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("grant_type", "client_credentials"));
        params.add(new BasicNameValuePair("scope", scope));
        //params.add(new BasicNameValuePair("code", "your-authorization-code"));
        params.add(new BasicNameValuePair("client_id", clientId));
        //params.add(new BasicNameValuePair("client_secret", clientSecret));
        //params.add(new BasicNameValuePair("redirect_uri", redirectUrl));
        params.add(new BasicNameValuePair("client_assertion_type", "urn:ietf:params:oauth:client-assertion-type:jwt-bearer"));
        params.add(new BasicNameValuePair("client_assertion", jwt));
        
        
        httpPost.setEntity(new UrlEncodedFormEntity(params));
        HttpResponse response = httpClient.execute(httpPost);
        InputStream responseStream = response.getEntity().getContent();
        BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream));
        StringBuilder responseBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            responseBuilder.append(line);
        }
        String responseBody = responseBuilder.toString();
        JsonObject jsonObject = new JsonObject(); 
        JsonParser jsonParser = new JsonParser();
        jsonParser.parse(responseBody).getAsJsonObject();
        String accessToken = jsonObject.get("access_token").getAsString();
        return accessToken;
    }
    
    
}