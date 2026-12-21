package com.example.service.constant;

public class UrlConstant {

//    API Login
    public static final String API_LOGIN = "/api/login";

//    API Register
    public static final String API_REGISTER = "/api/register";

//    API PROFILE PRIVATE
    public static final String API_PROFILE = "api/profile";

//    API UPDATE_USERNAME
    public static final String UPDATE_USERNAME = "/api/users/update_username";

//    API UPDATE_PASSWORD
    public static final String UPDATE_PASSWORD = "/api/users/update_password";

//    API UPLOAD_AVATAR_URL
    public static final String API_UPLOAD_AVATAR = "/api/upload_avatar_url";

//    API SAVE AVATAR
    public static final String API_SAVE_AVATAR = "/api/save_avatar";


    public static final String API_GET_SONGS_ID = "/api/user/{userId}/songs";

    public static final String API_DELETE_ID = "/api/delete/song/{id}";

    public static final String GET_FILE_LIST = "/api/get_file_list";

    public static final String SEARCH = "/api/search";

//    API GET USER PROFILE
    public static final String GET_USER_PROFILE = "/api/users/{uuid}/profile";

//    API_LOGIN_GOOGLE
    public static final String API_LOGIN_GOOGLE = "/api/login_google";

    public static final String FORGOT_PASSWORD = "/api/forgot_password";

//    public static final String TRACKING = "/api/track/watch/time";

    public static final String RESET_PASSWORD= "/api/reset_password";


//    API UPLOAD MINIO URL
    public static final String UPLOAD_MINIO_URL = "/api/upload_minio_url";

//    API UPLOAD MINIO SAVE
    public static final String UPLOAD_MINIO_SAVE = "/api/upload_minio_save";

//    API UDATE DB HLS
    public static final String UPDATE_DB_HLS = "/api/update_db_hls";

//    API PLAY UUID
    public static final String PLAY_UUID = "api/play/{uuid}";


    public static final String UPDATE_TITLE_SONGS = "/api/songs/title/{title}";

    public static final String SUBSCRIBE = "/api/user/subscribe/{creatorId}";

    public static final String UNSUBSCRIBE = "/api/user/unsubscribe/{creatorId}";
}
