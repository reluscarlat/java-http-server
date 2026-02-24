package org.example.httpserver;

import org.example.httpserver.config.Configuration;
import org.example.httpserver.config.ConfigurationManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class HttpServer {
    public static void main(String[] args) {
        System.out.println("Server starting...");

        ConfigurationManager configurationManager = ConfigurationManager.getInstance();
        configurationManager.loadConfigurationFile("./src/main/resources/http.json");

        Configuration currentConfiguration = configurationManager.getCurrentConfiguration();
        System.out.println("Using port = " + currentConfiguration.getPort());
        System.out.println("Using web root = " + currentConfiguration.getWebroot());

        try {
            ServerSocket serverSocket = new ServerSocket(currentConfiguration.getPort());
            int counter = 1;

            while(counter < 30) {

                Socket socket = serverSocket.accept();
                System.out.println("\nCall:" + counter + ": Accepted connection from " + socket.getInetAddress() + ":" + socket.getPort());

                InputStream inputStream = socket.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                String line;
                while((line = reader.readLine()) != null) {
                    if (line.isEmpty()) break;
                    System.out.println(line);
                }

                OutputStream outputStream = socket.getOutputStream();

                // TODO reading

                // TODO writing
                String html = """
                        <html>
                            <head>
                                <title>Java HTTP Server</title>
                            </head>
                            <body>
                                <h1>This page was served by the HTTP server.</h1>
                            </body>
                        </html>""";

                String CRLF = "\r\n"; //13, 10 as bites
                String response =
                        "HTTP/1.1 200 OK" + CRLF + // Status Line : HTTP_VERSION RESPONSE_CODE RESPONSE_MESSAGE
                                "Content-Length: " + html.getBytes().length + CRLF + // HEADER - all headers finish with CRLF
                                CRLF +
                                html;

                outputStream.write(response.getBytes());

                // Close the resources
                inputStream.close();
                outputStream.close();
                socket.close();

                counter++;
            }

            serverSocket.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}