package com.gdb.file;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/**
 * Manages timestamped backups of data files and maintains retention limits.
 */
public class BackupManager {

    // ============================================================
    // 📝 STEP 6: Implement backup(String path, int maxBackups)
    //
    // INSTRUCTIONS:
    //   1. If target path does not exist, return early.
    //   2. Copy target file to path + ".bak." + System.currentTimeMillis().
    //   3. Find all existing backup files for target path.
    //   4. If backup count exceeds maxBackups, delete the oldest backups.
    // ============================================================
    public static void backup(String path, int maxBackups) throws IOException {
        // TODO: Step 6 - create timestamped backup and prune excess backups
        File file=new File(path).getAbsoluteFile();
        if(!file.exists()||maxBackups<1){
            return;
        }
        long stamp=System.currentTimeMillis();
        String prefix=file.getName()+".bak.";
        File dir=file.getParentFile();
        while(new File(dir,prefix+stamp).exists()){
            stamp++;
        }
        Files.copy(file.toPath(),new File(dir,prefix+stamp).toPath());
        File[] copies=dir.listFiles((d,name)->name.matches(java.util.regex.Pattern.quote(prefix)+"[0-9]+"));
        if(copies!=null){
            Arrays.sort(copies);
            for(int i=0;i<copies.length-maxBackups;i++){
                Files.delete(copies[i].toPath());
            }
        }
    }
}
