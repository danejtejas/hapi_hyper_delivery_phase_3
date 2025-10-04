package com.hapihyper.delivery.modelmanager;

public interface ModelManagerListener {
    //public void onError(VolleyError error);
    public void onError();

    public void onSuccess(String json);
}
