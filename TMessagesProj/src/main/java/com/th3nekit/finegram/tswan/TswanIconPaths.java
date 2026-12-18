package com.th3nekit.finegram.tswan;

import com.th3nekit.finegram.tswan.TswanUiIcons.Glyph;

import static org.telegram.messenger.R.drawable.*;

/** Single 24dp grid for tab, drawer, settings and composer artwork. */
final class TswanIconPaths {
    private static Glyph shape(String outline, String detail) {
        return new Glyph(outline, detail, outline);
    }

    private static final String CIRCLE = "M3,12a9,9 0,1 0,18,0a9,9 0,1 0,-18,0Z";
    private static final String TILE = "M3,8Q3,3 8,3H16Q21,3 21,8V16Q21,21 16,21H8Q3,21 3,16Z";
    private static final String FACE = "M8.5,9a3.5,3.5 0,1 0,7,0a3.5,3.5 0,1 0,-7,0Z";
    private static final String STAR = "M12,3L15,8.5L21,9.5L16.5,14L17.5,20.5L12,17.5L6.5,20.5L7.5,14L3,9.5L9,8.5Z";

    static Glyph create(int id) {
        if (id == msg_message || id == settings_chat || id == settings_chats_filled_solar)
            return shape("M3,11.5Q3,3 12,3Q21,3 21,11.5Q21,20 12,20Q9,20 8,19L3,21L4,16Q3,14 3,11.5Z", "M8,10H16M8,14H13");
        if (id == msg_contacts || id == left_status_profile || id == msg_openprofile || id == settings_account)
            return shape(CIRCLE, FACE+"M5.5,18Q12,11 18.5,18");
        if (id == msg_groups)
            return shape("M5,8.5a3.5,3.5 0,1 0,7,0a3.5,3.5 0,1 0,-7,0Z M3,19Q3,14 8.5,14Q14,14 14,19Z", "M15,5Q21,8 15,12M17,14Q21,15 21,19");
        if (id == msg_calls)
            return shape("M4,4Q6,2 8,4L10,8L8,11Q9,14 13,16L16,14L20,16Q22,18 20,20Q17,23 10,18Q4,14 3,8Q2,6 4,4Z", "M14,4Q19,5 20,10M14,8L16,10");
        if (id == tabs_news_24)
            return shape(TILE, "M7,8H17M7,12H11V16H7ZM15,12H17M15,16H17");
        if (id == settings_filled_solar || id == msg_settings || id == msg_settings_old || id == msg_photo_settings_solar)
            return shape("M10,3H14L15,5L18,6L20,8L19,11V13L20,16L18,18L15,19L14,21H10L9,19L6,18L4,16L5,13V11L4,8L6,6L9,5Z",
                    "M8.5,12a3.5,3.5 0,1 0,7,0a3.5,3.5 0,1 0,-7,0Z");
        if (id == outline_header_search)
            return new Glyph("M3,10.5a7.5,7.5 0,1 0,15,0a7.5,7.5 0,1 0,-15,0Z M16,16L21,21", "M7,10Q7,8 10,7", "M3,10.5a7.5,7.5 0,1 0,15,0a7.5,7.5 0,1 0,-15,0Z");
        if (id == msg_archive || id == fg_settings_archive_solar)
            return shape("M5,4H19Q21,4 21,6V8Q21,10 19,10H5Q3,10 3,8V6Q3,4 5,4ZM5,10V17Q5,20 8,20H16Q19,20 19,17V10Z", "M10,14H14");
        if (id == msg_saved || id == fg_settings_saved_solar)
            return shape("M5,20V7Q5,3 9,3H15Q19,3 19,7V20L12,16Z", "M9,8H15");
        if (id == msg_home)
            return shape("M3,11Q3,9 5,8L10,4Q12,2 14,4L19,8Q21,9 21,11V17Q21,21 17,21H7Q3,21 3,17Z", "M9,16H15");
        if (id == msg_delete || id == menu_delete_old)
            return shape("M3,6H21M5,6L6,18Q6,21 9,21H15Q18,21 18,18L19,6Z M9,6V5Q9,3 11,3H13Q15,3 15,5V6", "M10,10V16M14,10V16");
        if (id == settings_palette_filled_solar || id == msg_colors || id == msg_theme)
            return shape("M21,11Q21,15 17,15H15Q13,15 14,18Q15,21 12,21A9,9 0,1 1,21,11Z", "M7,12h0.3M9,8h0.3M13,7h0.3M17,10h0.3");
        if (id == msg_channel || id == msg_channel_solar)
            return shape("M3,10Q3,8 5,8H9L18,4V18L9,14H5Q3,14 3,12Z", "M9,8V14M6,14L8,20H11L9,14M21,10V12");
        if (id == msg_qrcode)
            return shape("M4,4H10V10H4ZM14,4H20V10H14ZM4,14H10V20H4Z", "M14,14H17V17H14V20M20,14V15M19,20H20");
        if (id == msg_customize || id == fg_plugin_puzzle || id == fg_settings_plugins)
            return shape("M4,5H9Q9,2 12,2Q15,2 15,5H20V10Q16,10 16,13Q16,16 20,16V20H14Q14,17 11,17Q8,17 8,20H4Z", null);
        if (id == msg_stats || id == settings_data)
            return shape(CIRCLE, "M8,15V12M12,15V8M16,15V10");
        if (id == msg_viewintopic || id == msg_stories_stealth2)
            return shape("M4,20V11A8,8 0,1 1,20,11V20L16,17L12,20L8,17Z", "M9,10V11M15,10V11");
        if (id == msg_secret || id == settings_privacy || id == settings_policy || id == settings_privacy_solar_filled)
            return shape("M4,6L12,3L20,6V11Q20,17 12,21Q4,17 4,11Z", "M9,12L11,14L15,10");
        if (id == msg_block) return shape(CIRCLE, "M6,6L18,18");
        if (id == msg_view_file)
            return shape("M5,6Q5,3 8,3H14L19,8V18Q19,21 16,21H8Q5,21 5,18Z", "M13,4V9H18M9,13H15M9,17H12");
        if (id == msg_forward)
            return shape("M3,19Q3,9 13,9V4L21,12L13,19V15Q6,15 3,19Z", null);
        if (id == settings_gift || id == msg_gift_premium || id == msg_input_gift)
            return shape("M3,8H21V12H3ZM5,12V20H19V12Z", "M12,20V8C4,8 6,0 10,4L12,8L14,4C18,0 20,8 12,8");
        if (id == msg_premium_liststar || id == settings_stars || id == settings_premium)
            return shape(STAR, null);
        if (id == msg_background || id == msg_photo_blur)
            return shape(TILE, "M4,16L7,13L11,16L16,11L20,15M9,8H10");
        if (id == settings_folders || id == msg_folders)
            return shape("M3,7Q3,4 6,4H10L13,7H18Q21,7 21,10V17Q21,20 18,20H6Q3,20 3,17Z", "M4,11H20");
        if (id == settings_sounds)
            return shape("M4,17L6,13V10Q6,4 12,4Q18,4 18,10V13L20,17Z", "M10,20Q12,22 14,20M12,3V4");
        if (id == settings_power)
            return shape("M4,6H17Q19,6 19,8V16Q19,18 17,18H4Q2,18 2,16V8Q2,6 4,6Z", "M22,11V13M12,9L9,12H13L10,15");
        if (id == settings_language || id == fg_settings_bypass)
            return shape(CIRCLE, "M3,12H21M12,3Q5,12 12,21Q19,12 12,3");
        if (id == settings_devices)
            return new Glyph("M3,6Q3,4 5,4H17Q19,4 19,6V8M3,6V15H10M13,10H21V20H13Z", "M4,19H10M17,17h0.1", "M3,6Q3,4 5,4H17Q19,4 19,6V8H11V15H3ZM13,10H21V20H13Z");
        if (id == settings_business)
            return shape("M3,9Q3,7 5,7H19Q21,7 21,9V18Q21,20 19,20H5Q3,20 3,18ZM8,7V4H16V7", "M3,12H21M12,12V14");
        if (id == settings_ask || id == settings_faq)
            return shape(CIRCLE, "M9,10C9,5 17,6 15,10Q15,11 12,13V14M12,17h0.1");
        if (id == settings_features)
            return shape("M10,5Q11,12 18,13Q11,14 10,21Q9,14 2,13Q9,12 10,5Z", "M18,3V9M15,6H21");
        if (id == msg_add)
            return shape(CIRCLE, "M7,12H17M12,7V17");
        if (id == msg_bot)
            return shape("M3,10Q3,7 6,7H18Q21,7 21,10V17Q21,20 18,20H6Q3,20 3,17Z", "M12,3V7M8,12V13M16,12V13M11,16H13");
        if (id == msg_input_attach2 || id == msg_input_attach2_solar)
            return new Glyph("M19,11L11,19C6,24 0,17 5,12L13,4C17,0 22,5 18,9L11,16Q8,18 8,15L15,8",
                    null, "M4,16L16,4L19,7L8,19Z");
        if (id == msg_emoji_smiles)
            return shape(CIRCLE, "M8.5,9.5V10M15.5,9.5V10M8,14Q12,19 16,14");
        if (id == input_mic)
            return shape("M8.5,6.5a3.5,3.5 0,0 1,7,0V11a3.5,3.5 0,0 1,-7,0Z", "M5,11A7,7 0,0 0,19,11M12,18V21");
        if (id == input_video)
            return shape(CIRCLE, "M10,8L16,12L10,16Z");
        if (id == input_keyboard)
            return shape("M3,8Q3,5 6,5H18Q21,5 21,8V16Q21,19 18,19H6Q3,19 3,16Z", "M7,10h0.3M12,10h0.3M17,10h0.3M8,14H16");
        if (id == msg_sticker)
            return shape("M3,9Q3,3 9,3H15Q21,3 21,9V14L14,21H9Q3,21 3,15Z", "M14,21V17Q14,14 17,14H21M8,9V10M14,9V10");
        if (id == send_plane_24 || id == fg_settings || id == fg_settings_bra)
            return shape("M3,10L21,3L15,21L11,14Z", "M11,14L20,4");
        if (id == input_schedule)
            return shape(CIRCLE, "M12,7V12L16,14");
        if (id == input_done)
            return new Glyph("M4,12L10,18L20,6", null, CIRCLE);
        if (id == iv_fullscreen)
            return new Glyph("M4,10V4H10M14,20H20V14M4,14V20H10M14,4H20V10", null, TILE);
        if (id == settings_camera_filled_solar)
            return shape("M3,10Q3,7 6,7H8L10,4H14L16,7H18Q21,7 21,10V17Q21,20 18,20H6Q3,20 3,17Z", "M8.5,13a3.5,3.5 0,1 0,7,0a3.5,3.5 0,1 0,-7,0Z");
        if (id == msg_filled_data_music)
            return new Glyph("M9,16V6L19,4V14M9,17a3,3 0,1 0,-6,0a3,3 0,1 0,6,0ZM19,15a3,3 0,1 0,-6,0a3,3 0,1 0,6,0Z", "M9,10L19,8", "M9,10V6L19,4V8ZM9,17a3,3 0,1 0,-6,0a3,3 0,1 0,6,0ZM19,15a3,3 0,1 0,-6,0a3,3 0,1 0,6,0Z");
        if (id == fg_settings_cards)
            return shape("M3,11Q3,8 6,8H18Q21,8 21,11V17Q21,20 18,20H6Q3,20 3,17Z", "M6,4H18M7,13H14M7,16H11");
        if (id == settings_info_filled_solar)
            return shape(CIRCLE, "M12,11V16M12,7V7.2");
        if (id == msg_gif)
            return new Glyph("M9,8H7Q4,8 4,12Q4,16 7,16H9V12H8M12,8V16M16,16V8H20M16,12H19", null, TILE);
        if (id == ic_ab_back)
            return new Glyph("M20,12H4M11,5L4,12L11,19", null, "M11,5L4,12L11,19Z");
        if (id == ic_ab_other)
            return new Glyph("M12,4V6M12,11V13M12,18V20", null, "M9,5Q9,2 12,2Q15,2 15,5V19Q15,22 12,22Q9,22 9,19Z");
        return null;
    }
}
