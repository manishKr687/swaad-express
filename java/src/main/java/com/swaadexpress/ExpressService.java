package com.swaadexpress;

import org.springframework.stereotype.Service;

/** Express delivery (written by the AI assistant). Rule: Rs 30 extra, only before 10 pm. */
@Service
public class ExpressService {
  public static final int EXPRESS_FEE = 30;

  public int expressFee(int hour) {
    if (hour < 22) {
      return EXPRESS_FEE;
    }
    return 0;
  }
}
