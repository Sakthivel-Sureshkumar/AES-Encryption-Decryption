//file handler code converting the file into bytes
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
// no files can be directly selected and modified, because if any error or crash in between may lead to complete loss of the file
//we read the file and then store the file byte by bytes in the memory and then copying to the newfile for encryption and decryption to prevent the loss of the original file

public class FileHandler {
    public static byte[] readFile(File file) throws IOException{
        FileInputStream fis=null;
        byte[] data=new byte[(int) file.length()]; //because file.length() will always returns long,but the array size should always be in the int type;
        try {
            fis = new FileInputStream(file);
            fis.read(data); //this will store the file memory in the byte type in the data, source:Notepad fileencryp
            //fis.read(data) reads the file byte by byte and fills them into the array:
        } finally{
            if(fis!=null){
                fis.close(); //this will close the file input stream
            }
        }

        return data; //returning the byte array in which the actual file is stored in the memory
    }

    public static void writeFile(File file, byte[] data) throws IOException{
        FileOutputStream fos=null;

        try{
            fos=new FileOutputStream(file); //opens the file for writing
            //here data is the copyfile in the main method
            fos.write(data); //copy the file from the memory in the new file -> clarity in the main method
        }
        finally {
            if(fos!=null) fos.close();
        }
    }


}
