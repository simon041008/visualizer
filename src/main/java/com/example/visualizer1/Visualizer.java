package com.example.visualizer1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Arrays;

public class Visualizer extends Application {


    private boolean playing = false;
    private int canvas_hight = 300;
    private int canvas_width = 800;
    private double bardistance = 4.5;
    private int barcount = 100;
    private int visiblebars = barcount/2;
    private double barwidth;
    private String bgColor = "#111111";
    private boolean rainbow = true;
    private double[] smoothing = new double[barcount];
    private double gain = 1.6;
    private boolean settingsopen = false;

    private float barweight = 0.0089F;
    private String titel = "Ether Disco";
    Media song;
    MediaPlayer player;

    Button b = new Button("▷");
    Button setting = new Button("⚙");
    Button skip = new Button("▷▷");
    Button back = new Button("◁◁");
    Button files = new Button("\uD83D\uDCC2");
    Label a = new Label("AUDIO VISUALIZER");
    Stage stage;
    GraphicsContext gc;



    @Override
    public void start(Stage stage){
        this.stage = stage;
        //buttons designen
        buttonstyle(b);
        buttonstyle(setting);
        buttonstyle(skip);
        buttonstyle(back);
        buttonstyle(files);
        HBox buttons = new HBox(10,back,b,skip,files,setting);
        Canvas visual = new Canvas(canvas_width,canvas_hight);
        gc = visual.getGraphicsContext2D();
        VBox stack1 = new VBox(10,a,buttons, visual);



        a.setTextFill(Color.WHITESMOKE);
        stack1.setStyle("-fx-background-color: " + bgColor + ";");


        loadSong(getClass().getResource("ether-disco.mp3").toExternalForm(), "Ether Disco");


        //Play Button
        b.setOnAction(e -> {
            if (playing == false){
                player.play();
                playing = true;
                a.setText("PLAYING:  " + titel);
                b.setText("||");
            }
            else {
                player.pause();
                playing = false;
                a.setText("PAUSED");
                b.setText("▷");

            }
        });

        setting.setOnAction(event -> {
            if(!settingsopen) {
                settingsopen = true;
                openSettings();
            }
        });

        files.setOnAction(event -> {
            FileChooser f = new FileChooser();
            f.setTitle("Song Auswählen");
            f.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio", "*.mp3", "*.wav"));
            File file =f.showOpenDialog(stage);
            if (file != null) { loadSong(file.toURI().toString(), file.getName()); }
        });

        skip.setOnAction(event -> {
           if (player.getTotalDuration().isUnknown()){
               return;
            }
            else{
                double newtime = Math.min(player.getCurrentTime().toSeconds() + 10, player.getTotalDuration().toSeconds());
                player.seek(Duration.seconds(newtime));
            }
        });

        back.setOnAction(event -> {
            if (player.getTotalDuration().isUnknown()){
                return;
            }
            else {
                double newtime = Math.max(player.getCurrentTime().toSeconds() - 10, 0);
                player.seek(Duration.seconds(newtime));
            }
        });

        //Stage
        Scene scene = new Scene(stack1, canvas_width + 80, canvas_hight + 80);
        stage.setTitle("Audio Visualizer");

        stage.setScene(scene);
        stage.show();
    }

    public void buttonstyle(Button b){
        b.setBackground(Background.fill(Color.web(bgColor)));
        b.setTextFill(Color.WHITESMOKE);
    }

    public void openSettings(){


        //EINSTELLUNGSBUTTONS
        Label et1 = new Label("EINSTELLUNGEN");
        et1.setTextFill(Color.WHITESMOKE);
        Label et2 = new Label("Verstärkung");
        et2.setTextFill(Color.WHITESMOKE);
        Label et3 = new Label("Anzahl");
        et3.setTextFill(Color.WHITESMOKE);
        Label et4 = new Label("Abstand");
        et4.setTextFill(Color.WHITESMOKE);
        CheckBox rainbowja = new CheckBox("Regenbogen");
        rainbowja.setTextFill(Color.WHITESMOKE);
        Slider gainSlider = new Slider(0.5, 2.0, gain);
        Slider barslider = new Slider(2,barcount,visiblebars);
        Slider distanceslider = new Slider(1,20,bardistance);
        VBox anzeige2 = new VBox(10,et1,rainbowja,et2,gainSlider,et3,barslider,et4,distanceslider);
        anzeige2.setPadding(new Insets(15));
        anzeige2.setStyle("-fx-background-color: " + bgColor + ";");

        rainbowja.setSelected(rainbow);
        rainbowja.setOnAction(event -> {

            if (rainbow==true) {
                rainbow = false;
            }
            else {
                rainbow = true;
            }
        });
        gainSlider.valueProperty().addListener((obs, alt, neu) -> {
            gain = neu.doubleValue();
        });
        barslider.valueProperty().addListener((obs, alt, neu) -> {
            visiblebars = (int) neu.doubleValue();
        });
        distanceslider.valueProperty().addListener((obs, alt, neu) -> {
            bardistance = neu.doubleValue();
        });



        Scene settingsScene = new Scene(anzeige2, 300, 400);
        Stage settingsStage = new Stage();
        settingsStage.setTitle("Einstellungen");
        settingsStage.setScene(settingsScene);
        settingsStage.show();
        settingsStage.setOnHidden(event -> settingsopen = false);
    }


    public void loadSong(String uri, String name){
       try  {
            song =new Media(uri);
            player = new MediaPlayer(song);

       } catch (Exception e) {
           a.setText("Datei nicht lesbar");
           return;
       }
        Arrays.fill(smoothing, 0);
        MediaPlayer oldPlayer = player;
        player.setAudioSpectrumNumBands(barcount);
        player.setAudioSpectrumListener((timestamp, duration, magnitudes, phases) -> {

            barwidth = (double) canvas_width / visiblebars;
            gc.setFill(Color.web(bgColor));

            gc.fillRect(0,0,canvas_width,canvas_hight);
            for (int i = 0; i < visiblebars; i++){       //BALKEN ZEICHNEN HIER

                if (rainbow == true){    //Rainbow mode
                    gc.setFill(Color.hsb(i * 360.0 / visiblebars, 0.75,1));

                }
                else {
                    gc.setFill(Color.WHITE);
                }

                //SMOOTHING
                float hoehe = Math.max(0, (magnitudes[i] + 60) / 60);
                if (hoehe >= smoothing[i]){
                    smoothing[i] = hoehe;
                }
                else{
                    smoothing[i] = Math.max(smoothing[i] - barweight, hoehe);

                }
                double pixel = Math.min(canvas_hight, smoothing[i] * canvas_hight * gain);
                //ZEICHNEN
                gc.fillRoundRect(
                        i * barwidth,
                        canvas_hight - pixel,
                        Math.max(1,barwidth - bardistance),
                        pixel * 1.5,
                        10,
                        10);
            }

        });

        player.setAudioSpectrumInterval(0.01); //Refresh rate
        if (oldPlayer != null) {
            oldPlayer.stop();
            oldPlayer.dispose();
        }
        playing = false;
        b.setText("▷");
        titel = name;
        a.setText(name);
    }
}
