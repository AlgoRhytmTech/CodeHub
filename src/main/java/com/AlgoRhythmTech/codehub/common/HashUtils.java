package com.AlgoRhythmTech.codehub.common;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class HashUtils {
    private HashUtils(){

    }
    public static String sha256(byte[] data){
        if  (data == null)
            throw new IllegalArgumentException("Data must not be null");

        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash= digest.digest(data);

            StringBuilder result = new StringBuilder(hash.length*2);

            for(byte value:hash){
                result.append(String.format("%02x",value));
            }
            return result.toString();

        }
        catch(NoSuchAlgorithmException e){
            throw new IllegalStateException("SHA-256 algo not found",e);
        }
    }

}
