package gr.game;
import javafx.application.Application;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Random;
import javafx.scene.media.AudioClip;
import java.util.HashMap;
import javafx.scene.input.KeyCode;

public class Main extends Application {
    final int[] board = new int[9];
    final int[][] lines = {{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
    final Group world = new Group(), pieces = new Group();
    final Box[] tiles = new Box[9];
    final Rotate pitch = new Rotate(-25, Rotate.X_AXIS), yaw = new Rotate(-12, Rotate.Y_AXIS);
    final Label status = new Label(), scores = new Label();
    final ComboBox<String> mode = new ComboBox<>(), difficulty = new ComboBox<>();
    final CheckBox mute = new CheckBox("Mute"), music = new CheckBox("Music");
    final Slider volume = new Slider(0, 1, .55);
    final HashMap<String, AudioClip> sounds = new HashMap<>();
    final Random random = new Random();
    boolean cpu() { return "Player vs CPU".equals(mode.getValue()); }
    void sound(String name) { AudioClip a=sounds.get(name); if(a!=null && !mute.isSelected()) a.play(volume.getValue()); }
    void syncMusic() { AudioClip a=sounds.get("music"); if(a==null)return; a.setVolume(volume.getValue()*.35); if(music.isSelected()&&!mute.isSelected()){if(!a.isPlaying())a.play();}else a.stop(); }
    void loadAudio(){ for(String name:new String[]{"move_x","move_o","click","win","draw","music"}) {try {var url=getClass().getResource("/audio/"+name+".wav"); if(url!=null)sounds.put(name,new AudioClip(url.toExternalForm()));}catch(RuntimeException ex){System.err.println("Audio unavailable: "+name);}} if(sounds.containsKey("music"))sounds.get("music").setCycleCount(AudioClip.INDEFINITE); }
    @Override public void stop(){ai.stop();sounds.values().forEach(AudioClip::stop);}

    final PauseTransition ai = new PauseTransition(Duration.millis(350));
    int turn=1, sx=0, so=0, draws=0; boolean over=false, dragged=false;
    double mouseX, mouseY, startX, startY;
    PhongMaterial material(Color c) { var m = new PhongMaterial(c); m.setSpecularColor(Color.WHITE); m.setSpecularPower(55); return m; }
    Box box(double w,double h,double d,Color c) { var b=new Box(w,h,d); b.setMaterial(material(c)); return b; }
    @Override public void start(Stage stage) {
        loadAudio();
        mode.getItems().addAll("Local Multiplayer", "Player vs CPU"); mode.setValue("Local Multiplayer");
        difficulty.getItems().addAll("Easy", "Normal", "Expert"); difficulty.setValue("Expert"); difficulty.disableProperty().bind(mode.valueProperty().isNotEqualTo("Player vs CPU"));
        world.getTransforms().addAll(pitch,yaw);
        var base=box(344,344,22,Color.web("#192b43")); base.setTranslateZ(19); world.getChildren().add(base);
        for(int i=0;i<9;i++) { final int index=i; var t=box(100,100,14,Color.web("#334a65")); tiles[i]=t; t.setTranslateX((i%3-1)*110); t.setTranslateY((i/3-1)*110); t.setOnMouseClicked(e->{if(!dragged) play(index);}); t.setOnMouseEntered(e->{if(!over && board[index]==0)t.setMaterial(material(Color.web("#527ca5")));}); t.setOnMouseExited(e->{if(board[index]==0)t.setMaterial(material(Color.web("#334a65")));}); world.getChildren().add(t); }
        world.getChildren().add(pieces);
        var ambient=new AmbientLight(Color.web("#aabbd0")); var light=new PointLight(Color.WHITE); light.setTranslateX(-250); light.setTranslateY(-300); light.setTranslateZ(-450);
        var root3d=new Group(world,ambient,light);
        var view=new SubScene(root3d,800,550,true,SceneAntialiasing.BALANCED); view.setFill(Color.web("#101827"));
        var camera=new PerspectiveCamera(true); camera.setNearClip(.1); camera.setFarClip(4000); camera.setTranslateZ(-850); view.setCamera(camera);
        view.setOnMousePressed(e->{mouseX=startX=e.getSceneX();mouseY=startY=e.getSceneY();dragged=false;});
        view.setOnMouseDragged(e->{double x=e.getSceneX(),y=e.getSceneY(); if(Math.hypot(x-startX,y-startY)>4) dragged=true; if(dragged){yaw.setAngle(yaw.getAngle()+(x-mouseX)*.5);pitch.setAngle(Math.max(-65,Math.min(65,pitch.getAngle()-(y-mouseY)*.5)));}mouseX=x;mouseY=y;});
        view.setOnScroll(e->camera.setTranslateZ(Math.max(-1500,Math.min(-600,camera.getTranslateZ()+e.getDeltaY()))));
        var reset=new Button("New Round"); reset.setOnAction(e->{sound("click");reset();}); var cameraReset=new Button("Reset Camera"); cameraReset.setOnAction(e->{pitch.setAngle(-25);yaw.setAngle(-12);camera.setTranslateZ(-850);});
        mode.setOnAction(e->{sound("click");sx=so=draws=0;reset();}); difficulty.setOnAction(e->{sound("click");reset();});
        mute.setOnAction(e->syncMusic()); music.setOnAction(e->syncMusic()); volume.valueProperty().addListener((o,a,b)->syncMusic()); volume.setPrefWidth(110);
        var clearScore=new Button("Reset Score"); clearScore.setOnAction(e->{sound("click");sx=so=draws=0;reset();});
        var volumeLabel=new Label("Volume"); volumeLabel.setStyle("-fx-text-fill: #aabbd0;");
        for(var c:new CheckBox[]{mute,music})c.setStyle("-fx-text-fill: white;");
        var header=new Label("TIC TAC TOE  /  3D DELUXE"); header.setStyle("-fx-font-size: 25; -fx-font-weight: bold; -fx-text-fill: white;");
        for(var l:new Label[]{status,scores}) l.setStyle("-fx-font-size: 16; -fx-text-fill: white;");
        var controls=new HBox(10,reset,cameraReset,clearScore,mode,difficulty); controls.setAlignment(Pos.CENTER);
        var audioControls=new HBox(12,mute,music,volumeLabel,volume); audioControls.setAlignment(Pos.CENTER);
        var top=new VBox(9,header,status,scores,controls,audioControls); top.setAlignment(Pos.CENTER); top.setPadding(new Insets(15));
        var pane=new StackPane(view); view.widthProperty().bind(pane.widthProperty());view.heightProperty().bind(pane.heightProperty());
        var hint=new Label("Click to play  •  Drag to rotate  •  Scroll to zoom"); hint.setStyle("-fx-text-fill: #aabbd0; -fx-padding: 12;");
        var root=new BorderPane(pane,top,null,hint,null); BorderPane.setAlignment(hint,Pos.CENTER);root.setStyle("-fx-background-color: #101827;");
        ai.setOnFinished(e->{if(!over && cpu() && turn==2) {var free=new ArrayList<Integer>();for(int i=0;i<9;i++)if(board[i]==0)free.add(i);
            if(!free.isEmpty() && ("Easy".equals(difficulty.getValue()) || ("Normal".equals(difficulty.getValue()) && random.nextDouble()<.35))){place(free.get(random.nextInt(free.size())));return;} int best=-1,value=-100;for(int i=0;i<9;i++)if(board[i]==0){board[i]=2;int v=minimax(1,0);board[i]=0;if(v>value){value=v;best=i;}}if(best>=0) place(best);}});
        reset(); stage.setTitle("Tic Tac Toe 3D Deluxe");var scene=new Scene(root,960,780,true); scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm()); scene.setOnKeyPressed(e->{if(e.getCode()==KeyCode.N){sound("click");reset();}else if(e.getCode()==KeyCode.R)cameraReset.fire();else if(e.getCode()==KeyCode.M)mute.fire();});stage.setScene(scene);stage.setMinWidth(780);stage.setMinHeight(500);stage.show();
    }
    void play(int i){if(!over && board[i]==0 && !(cpu() && turn==2)) place(i);}
    void place(int i){board[i]=turn;sound(turn==1?"move_x":"move_o");Group p=new Group();Color color=turn==1?Color.web("#25cfff"):Color.web("#ff8b38");
        if(turn==1){for(int angle:new int[]{45,-45}){Box bar=box(76,15,20,color);bar.setRotationAxis(Rotate.Z_AXIS);bar.setRotate(angle);p.getChildren().add(bar);}}
        else {p.getChildren().add(torus(color));}
        p.setTranslateX((i%3-1)*110);p.setTranslateY((i/3-1)*110);p.setTranslateZ(-70);p.setMouseTransparent(true);pieces.getChildren().add(p);
        var drop=new TranslateTransition(Duration.millis(280),p);drop.setToZ(-18);drop.setInterpolator(Interpolator.EASE_OUT);drop.play();
        int w=winner();if(w!=0){over=true;sound("win");if(w==1)sx++;else so++;for(int[] l:lines)if(board[l[0]]==w&&board[l[1]]==w&&board[l[2]]==w)for(int j:l)tiles[j].setMaterial(material(Color.web("#268364")));status.setText((w==1?"X":"O")+" wins!");}else if(full()){over=true;sound("draw");draws++;status.setText("Draw!");}else{turn=3-turn;status.setText(turn==1?"X to move":"O to move");if(cpu()&&turn==2)ai.playFromStart();}updateScores();}
    MeshView torus(Color color){
        int n=64,m=16; TriangleMesh mesh=new TriangleMesh(); mesh.getTexCoords().addAll(0,0);
        for(int i=0;i<n;i++)for(int j=0;j<m;j++){double a=2*Math.PI*i/n,b=2*Math.PI*j/m,r=29+8*Math.cos(b);mesh.getPoints().addAll((float)(r*Math.cos(a)),(float)(r*Math.sin(a)),(float)(8*Math.sin(b)));}
        for(int i=0;i<n;i++)for(int j=0;j<m;j++){int a=i*m+j,b=((i+1)%n)*m+j,c=((i+1)%n)*m+(j+1)%m,d=i*m+(j+1)%m;mesh.getFaces().addAll(a,0,b,0,c,0,a,0,c,0,d,0);mesh.getFaceSmoothingGroups().addAll(1,1);}
        MeshView v=new MeshView(mesh);v.setCullFace(CullFace.NONE);v.setMaterial(material(color));return v;
    }
    int winner(){for(int[] l:lines)if(board[l[0]]!=0&&board[l[0]]==board[l[1]]&&board[l[1]]==board[l[2]])return board[l[0]];return 0;}
    boolean full(){for(int n:board)if(n==0)return false;return true;}
    int minimax(int player,int depth){int w=winner();if(w!=0)return w==2?10-depth:depth-10;if(full())return 0;int best=player==2?-100:100;for(int i=0;i<9;i++)if(board[i]==0){board[i]=player;int v=minimax(3-player,depth+1);board[i]=0;best=player==2?Math.max(best,v):Math.min(best,v);}return best;}
    void updateScores(){scores.setText("X: "+sx+"     O: "+so+"     Draws: "+draws);}
    void reset(){ai.stop();Arrays.fill(board,0);pieces.getChildren().clear();for(Box t:tiles)t.setMaterial(material(Color.web("#334a65")));turn=1;over=false;status.setText("X to move");updateScores();}
    public static void main(String[] args){launch(args);}
}
