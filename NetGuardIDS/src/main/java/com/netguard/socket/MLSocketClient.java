/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.socket;

import com.google.gson.Gson;
import java.io.*;
import java.net.Socket;
import java.util.Properties;


public class MLSocketClient {

    private String host;
    private int    port;
    private final Gson gson = new Gson();

    public MLSocketClient() {
        loadConfig();
    }

    private void loadConfig() {
        try (InputStream is = getClass()
                .getResourceAsStream("/app.properties")) {
            Properties props = new Properties();
            props.load(is);
            host = props.getProperty("socket.host", "localhost");
            port = Integer.parseInt(props.getProperty("socket.port", "9090"));
        } catch (Exception e) {
            host = "localhost";
            port = 9090;
            System.err.println("[Socket] Config error, using defaults: " + e.getMessage());
        }
    }

   
    public SocketMessage predict(String featuresJson) throws IOException {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(
                 new OutputStreamWriter(socket.getOutputStream()), true);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()))) {

            // Send features
            out.println(featuresJson);
            System.out.println("[Socket] Sent features to Python ML server");

            // Receive response
            String response = in.readLine();
            System.out.println("[Socket] Received: " + response);

            return gson.fromJson(response, SocketMessage.class);

        } catch (IOException e) {
            System.err.println("[Socket] Connection failed: " + e.getMessage());
            throw e;
        }
    }

    
    public boolean isOnline() {
        try (Socket socket = new Socket(host, port)) {
            return socket.isConnected();
        } catch (IOException e) {
            return false;
        }
    }
}
