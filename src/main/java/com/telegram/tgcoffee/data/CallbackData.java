package com.telegram.tgcoffee.data;

public class CallbackData {
    public static final String MENU_OPEN = "menu_open";
    public static final String TRUE_CONSENT_MARKETING = "true_consent_marketing";
    public static final String FALSE_CONSENT_MARKETING = "false_consent_marketing";
    public static final String ORDER_START_OPEN_FROM_MENU =  "order_start_open_from_menu";
    public static final String ADMIN_PANEL_OPEN_FROM_MENU =  "admin_panel_open_from_menu";
    public static final String UPDATE_NAME_OPEN_FROM_MENU =  "update_name_open_from_menu";

    public static final String ORDER_START = "order:start";
    public static final String ORDER_CAT_PREFIX = "order:cat:";    // + {categoryId}
    public static final String ORDER_ITEM_PREFIX = "order:item:";  // + {itemId}
    public static final String ORDER_VAR_PREFIX = "order:var:";    // + {variantId} | none|{itemId}
    public static final String ORDER_CART_OPEN = "order:cart";
    public static final String ORDER_CHECKOUT = "order:checkout";

    public static final String PAY_METHOD_PREFIX = "pay:method:";  // + {method}|{orderId}
    public static final String PAY_CONFIRM_PREFIX = "pay:confirm:";// + {paymentId}
    public static final String PAY_BACK_TO_CART = "pay:back_to_cart";
}
