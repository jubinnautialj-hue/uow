package common

import org.springframework.beans.factory.annotation.Value
import org.springframework.web.multipart.MultipartFile

class FileUtil {

    /**
     * MultipartFile 转 File
     *
     * @param file
     * @throws Exception
     */
    static File multipartFileToFile(String fileDir, MultipartFile file) throws Exception {
        File toFile = null;
        if (file.equals("") || file.getSize() <= 0) {
            file = null;
        } else {
            InputStream ins = null;
            ins = file.getInputStream();
            long time = System.currentTimeMillis();
            String fileDirPath = fileDir+"temp/"+time+"/";
            filePathExists(fileDirPath);
            toFile = new File(fileDirPath+file.getOriginalFilename());
            inputStreamToFile(ins, toFile);
            ins.close();
        }
        return toFile;
    }

    static String filePathExists(String fileDirPath){
        File file = new File(fileDirPath);
        if(!file.exists()){//如果文件夹不存在
            file.mkdirs();//创建文件夹
        }
        return fileDirPath;
    }

    //获取流文件
    static void inputStreamToFile(InputStream ins, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();
            os.close();
            ins.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除本地临时文件
     * @param file
     */
    static void delteTempFile(File file) {
        if (file != null) {
            File del = new File(file.toURI());
            File parent = del.getParentFile();
            del.delete();
            parent.delete();
        }
    }
}