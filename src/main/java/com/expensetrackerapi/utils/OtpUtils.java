// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.utils;

import java.util.Random;

public class OtpUtils {

    // Generate a 6-digit OTP
    public static String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
}
