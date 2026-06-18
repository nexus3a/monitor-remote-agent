/*
 * Copyright 2025 Cube.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.monitor.util;

import com.monitor.agent.server.BufferedRandomAccessFileStream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import org.apache.commons.io.FilenameUtils;

/**
 *
 * @author Cube
 */
public class FileUtil {
    

    public static boolean copyFile(File src, File dest, boolean rewrite) throws IOException {
        if (dest.exists()) {
            if (!rewrite) {
                return false;
            }
            if (!dest.delete()) {
                return false;
            }
        }
        try (
                InputStream in = new BufferedInputStream(new FileInputStream(src));
                OutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {

            byte[] buffer = new byte[1024];
            int lengthRead;
            while ((lengthRead = in.read(buffer)) > 0) {
                out.write(buffer, 0, lengthRead);
                out.flush();
            }
        }
        catch (Exception ex) {
            return false;
        }
        return true;
    }
    
    
    public static boolean copyFileFragment(File src, long fromPos, long toPos, File dest) throws IOException {
        if (dest.exists()) {
            return false;
        }
        try (
                BufferedRandomAccessFileStream in = new BufferedRandomAccessFileStream(new RandomAccessFile(src, "r"), 1024);
                OutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {
            
            in.seek(fromPos);
            long bytesReadLeft = toPos - fromPos;

            byte[] buffer = new byte[1024];
            int lengthRead;
            while ((lengthRead = in.read(buffer)) > 0 && bytesReadLeft > 0) {
                lengthRead = (int) Math.min(lengthRead, bytesReadLeft);
                bytesReadLeft = bytesReadLeft - lengthRead;
                out.write(buffer, 0, lengthRead);
                out.flush();
            }
        }
        catch (Exception ex) {
            return false;
        }
        return true;
    }
    
    
    public static String cutSeparator(String pathName) {
        String separator = FilenameUtils.separatorsToSystem("/");
        String path = FilenameUtils.separatorsToSystem(pathName);
        return pathName.endsWith(separator) ? path.substring(0, path.length() - separator.length()) : path;
    }
    
    
    public static String terminateBySeparator(String pathName) {
        String separator = FilenameUtils.separatorsToSystem("/");
        String path = FilenameUtils.separatorsToSystem(pathName);
        return path.endsWith(separator) ? path : (path + separator);
    }
    
    
    public static String pathWithoutEnding(String pathName, String ending) {
        String separator = FilenameUtils.separatorsToSystem("/");
        String path = FilenameUtils.separatorsToSystem(pathName);
        String rest = ending.toLowerCase();
        if (path.toLowerCase().endsWith(separator + rest)) {
            path = path.substring(0, path.length() - rest.length() - 1);
        }
        return terminateBySeparator(path);
    }
    
    
    public static void checkForLocalResources(String pathName) throws FileLocationException {
        String p = pathName.trim();
        if (p.startsWith("\\\\") || p.startsWith("//")) {
            throw new FileLocationException("Only local file resources are allowed. Found: " + pathName);
        }
    }

    
}
