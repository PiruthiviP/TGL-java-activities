package com.gdb.logging;

import com.gdb.command.TransactionCommand;
import java.io.*;
import java.util.*;

public class TransactionLog {
    private static final String FILE_PATH="data/transactions.ser";

    // ============================================================
    // Helper: AppendableObjectOutputStream (COMPLETE — non-placeholder)
    // ============================================================
    private static class AppendableObjectOutputStream extends ObjectOutputStream {
        public AppendableObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }
        @Override
        protected void writeStreamHeader() throws IOException {
            reset();
            // do not write header when appending to an existing stream
        }
    }

    // ============================================================
    // 📝 STEP 7: Implement log(TransactionCommand cmd)
    //
    // INSTRUCTIONS:
    //   1. Create parent directory (data/) if missing.
    //   2. If file does not exist or is empty (length == 0), use new ObjectOutputStream(...).
    //   3. If file already has data, use new AppendableObjectOutputStream(new FileOutputStream(file, true)).
    //   4. Write cmd object, flush, and close stream.
    // ============================================================
    // TODO: log transaction command to binary file
    public synchronized void log(TransactionCommand cmd) throws IOException {
        // TODO: Step 7 - implement binary serialization logging
        File file=new File(FILE_PATH);
        if(file.getParentFile()!=null && !file.getParentFile().exists()){
            file.getParentFile().mkdirs();
        }
        boolean isNewOrEmpty=!file.exists() || file.length()==0;
        try (ObjectOutputStream out=isNewOrEmpty
                ? new ObjectOutputStream(new FileOutputStream(file))
                : new AppendableObjectOutputStream(new FileOutputStream(file,true))){
            out.writeObject(cmd);
            out.flush();
        }
    }

    // ============================================================
    // 📝 STEP 8: Implement readAll()
    //
    // INSTRUCTIONS:
    //   1. If file does not exist, return empty List.
    //   2. Open ObjectInputStream and loop calling readObject() until EOFException.
    //   3. Collect and return List<TransactionCommand>.
    // ============================================================
    // TODO: read and return all logged transaction commands
    public synchronized List<TransactionCommand> readAll() throws IOException,ClassNotFoundException {
        // TODO: Step 8 - deserialize all transaction commands from file
        List<TransactionCommand> list=new ArrayList<>();
        File file=new File(FILE_PATH);
        if(!file.exists() || file.length()==0){
            return list;
        }
        try (ObjectInputStream in=new ObjectInputStream(new FileInputStream(file))){
            while (true){
                try {
                    Object obj=in.readObject();
                    if(obj instanceof TransactionCommand){
                        list.add((TransactionCommand) obj);
                    }
                } catch (EOFException e){
                    break;
                }
            }
        }
        return list;
    }

    // ============================================================
    // 📝 STEP 9: Implement clear()
    //
    // INSTRUCTIONS:
    //   Delete the log file if it exists.
    // ============================================================
    // TODO: delete log file to reset history
    public synchronized void clear(){
        // TODO: Step 9 - delete log file if it exists
        File file=new File(FILE_PATH);
        if(file.exists()){
            file.delete();
        }
    }
}
