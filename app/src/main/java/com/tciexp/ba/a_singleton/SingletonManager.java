package com.tciexp.ba.a_singleton;

/**
 * Created by IT_NAVDEEP on 6/14/2018.
 */

public class SingletonManager {

    private volatile static SingletonManager obj;

    // Private constructor force use of getInstance()
    // to create singleton Object
    private SingletonManager() {
    }

    // Now only one thread can execute this at a time
    public static synchronized SingletonManager getInstance2() {
        if (obj == null)
            obj = new SingletonManager();
        return obj;
    }

    public static synchronized SingletonManager getInstance3() {
        if (obj == null)
            obj = new SingletonManager();
        return obj;
    }

    public static SingletonManager getInstanceBest() {
        if (obj == null) {
            synchronized (SingletonManager.class) {

                // Check again as multiple threads can reach the above step
                if (obj == null)
                    obj = new SingletonManager();
            }
        }
        return obj;
    }
}
