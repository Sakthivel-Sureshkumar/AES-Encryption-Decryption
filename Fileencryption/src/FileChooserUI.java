//file chooser code
import javax.swing.*;
import java.io.File;
public class FileChooserUI {
    public File chooseFile(){

        JFileChooser chooser= new JFileChooser();

        int res=chooser.showOpenDialog(null);
        if(res==JFileChooser.APPROVE_OPTION){
            return chooser.getSelectedFile();
        }

        return null;

    }
}
