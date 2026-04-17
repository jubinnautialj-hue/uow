## Campaign Dashboard

## Map

```shell
curl "https://uow-dev-app.lingyue-digital.com/as/query_segment" ^
  -H "Connection: keep-alive" ^
  -H "Accept: application/json" ^
  -H "userId: 111" ^
  -H "X-Requested-With: XMLHttpRequest" ^
  -H "User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/86.0.4240.183 Safari/537.36" ^
  -H "tenantId: 2" ^
  -H "Content-Type: application/json;charset=UTF-8" ^
  -H "Origin: https://uow-dev-app.lingyue-digital.com" ^
  -H "Sec-Fetch-Site: same-origin" ^
  -H "Sec-Fetch-Mode: cors" ^
  -H "Sec-Fetch-Dest: empty" ^
  -H "Referer: https://uow-dev-app.lingyue-digital.com/application/dc/index.html" ^
  -H "Accept-Language: zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7" ^
  -H "Cookie: _ga=GA1.2.419690710.1591670363; _gid=GA1.2.103718245.1607417027; acw_tc=2f624a3516074203847838555e5fbfd9ac81375bbb867f7aae1fa140eca92f; remember-me=Wm1IRU5Ca2pyRkQzUEpTSnpPaWwyZyUzRCUzRDpyYU13a0hEUk5IamZmZThWRWNxcTF3JTNEJTNE; SESSION=1a5da4ca-1b81-4cb3-b352-436e6d901d0e; _gat_gtag_UA_76633300_1=1" ^
  --data-binary "^[^{^\^"dimensions^\^":^[^{^\^"name^\^":^\^"province^\^",^\^"p_type^\^":^\^"String^\^",^\^"label^\^":^\^"^省^份^\^",^\^"category^\^":^\^"customer^\^"^}^],^\^"measures^\^":^[^{^\^"name^\^":^\^"customer^\^",^\^"label^\^":^\^"^人^数^总^和^\^",^\^"category^\^":^\^"customer^\^",^\^"operator^\^":^\^"sum^\^"^}^],^\^"widget_type^\^":^{^\^"selections^\^":^[^],^\^"widget_type^\^":^\^"map^\^",^\^"analytics_type^\^":^\^"segmentation^\^"^},^\^"date_interval^\^":^{^\^"fromDate^\^":^{^\^"type^\^":^\^"dynamic^\^",^\^"value^\^":^\^"0-year^\^"^},^\^"toDate^\^":^{^\^"type^\^":^\^"any^\^",^\^"value^\^":^\^"^\^"^}^},^\^"need_relative^\^":false,^\^"date_interval_relative^\^":^{^\^"fromDate^\^":^{^\^"type^\^":^\^"static^\^",^\^"value^\^":^\^"Invalid date^\^"^},^\^"toDate^\^":^{^\^"type^\^":^\^"static^\^",^\^"value^\^":^\^"Invalid date^\^"^}^},^\^"offlineCompute^\^":false,^\^"udo^\^":^{^\^"objId^\^":^\^"customer^\^",^\^"tableName^\^":^\^"customer^\^",^\^"columnName^\^":^\^"customer_id^\^"^},^\^"name^\^":^\^"^行^为1^：^关^注^公^众^号^\^",^\^"filters^\^":^{^\^"logicalOperator^\^":^\^"and^\^",^\^"subFilters^\^":^[^{^\^"conditions^\^":^[^{^\^"parameter^\^":^{^},^\^"property^\^":^\^"c_hand_over^\^",^\^"name^\^":^\^"^关^注^公^众^号^\^",^\^"description^\^":^{^\^"property^\^":^\^"^客^户^自^定^义^事^件-^交^车^\^",^\^"constraint^\^":^{^\^"descStr^\^":^\^"^\^",^\^"descArr^\^":^[^]^},^\^"value^\^":^\^"^\^"^},^\^"constraint^\^":^{^},^\^"category^\^":^\^"event.c_events^\^",^\^"to_string^\^":^\^"^客^户^自^定^义^事^件-^交^车^\^"^}^],^\^"logicalOperator^\^":^\^"and^\^"^}^],^\^"version^\^":2^},^\^"contrastiveConditions^\^":^[^]^}^]" ^
  --compressed
````

## Wechat

### URL Get http://localhost:8001/wechat

```shell
curl 'https://uow-dev-app.lingyue-digital.com/as/query' \
  -H 'Connection: keep-alive' \
  -H 'Accept: application/json' \
  -H 'userId: 3' \
  -H 'X-Requested-With: XMLHttpRequest' \
  -H 'User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 11_0_0) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/86.0.4240.198 Safari/537.36' \
  -H 'tenantId: 2' \
  -H 'Content-Type: application/json;charset=UTF-8' \
  -H 'Origin: https://uow-dev-app.lingyue-digital.com' \
  -H 'Sec-Fetch-Site: same-origin' \
  -H 'Sec-Fetch-Mode: cors' \
  -H 'Sec-Fetch-Dest: empty' \
  -H 'Referer: https://uow-dev-app.lingyue-digital.com/application/dc/index.html' \
  -H 'Accept-Language: zh-CN,zh;q=0.9' \
  -H 'Cookie: _ga=GA1.2.148011979.1594710378; clientchoice=DesktopClient; acw_tc=2f624a4916071831144295362e494ad1a516180a0b306f5f36652c01afacfb; SESSION=82ce3693-5916-4f40-ba50-8ef96db86b32; _gid=GA1.2.9666840.1607183132; _gat_gtag_UA_76633300_1=1' \
  --data-binary '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"operator":"not_empty"},"property":"wechat","description":{"property":"客户身份-微信openid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"identity","to_string":"客户身份-微信openid → 不为空"}]},{"logicalOperator":"or","conditions":[{"parameter":{"parameter":{},"value":2,"operator":"equal"},"property":"equal","description":{"property":"关注公众号-当前关注","constraint":{"descStr":"","descArr":[]},"value":"金石商贸"},"constraint":{"subscribe":true},"category":"channel.wechat","to_string":"关注公众号-当前关注 → 金石商贸"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}' \
  --compressed
````

### Request Payload

```json
{}
```

### Response

```json
{
  "status": 200,
  "message": "",
  "data": [
    {
      "customer_customer_sum": 5511756
    }
  ],
  "records": 0,
  "total": 0
}
```

## cp_data_overview

```json
[
  {
    "dimensions": [],
    "measures": [
      {
        "name": "customer",
        "label": "人数总和",
        "category": "customer",
        "operator": "sum"
      }
    ],
    "widget_type": {
      "selections": [],
      "widget_type": "num",
      "analytics_type": "segmentation"
    },
    "date_interval": {
      "fromDate": {
        "type": "dynamic",
        "value": "0-' + type + '"
      },
      "toDate": {
        "type": "any",
        "value": ""
      }
    },
    "need_relative": false,
    "date_interval_relative": {
      "fromDate": {
        "type": "static",
        "value": "Invalid date"
      },
      "toDate": {
        "type": "static",
        "value": "Invalid date"
      }
    },
    "offlineCompute": false,
    "udo": {
      "objId": "customer",
      "tableName": "customer",
      "columnName": "customer_id"
    },
    "name": "total",
    "filters": {
      "logicalOperator": "and",
      "subFilters": [
        {
          "conditions": [
            {
              "parameter": {},
              "property": "customer.event",
              "name": "关注公众号",
              "description": {
                "property": "任意事件",
                "constraint": {
                  "descStr": "",
                  "descArr": []
                },
                "value": ""
              },
              "constraint": {
                "props": []
              },
              "category": "customer.event",
              "to_string": "任意事件"
            }
          ],
          "logicalOperator": "and"
        },
        {
          "logicalOperator": "and",
          "conditions": [
            {
              "parameter": {
                "value": "ALL",
                "operator": "any"
              },
              "property": "equal",
              "description": {
                "property": "客户事件-参加营销活动",
                "constraint": {
                  "descStr": "[起止时间: 上线至今]",
                  "descArr": [
                    {
                      "property": "起止时间",
                      "value": "上线至今"
                    }
                  ]
                },
                "value": ""
              },
              "constraint": {
                "dateType": "dynamic",
                "dateTo": "any",
                "outboundEvents": "create_customer,upgrade_stage,downgrade_stage,change_owner,merge_customer,customer_wechat_unbinding,wechat_receive_reply,wechat_send_template_message,wechat_template_msg_delivered,wechat_send_subscribe_message,cashcoupon_sent,send_redpack,wechat_mass_send_message,wechat_mass_send_comment,cookie_mapped,session_start_from,session_stop_from,email_requested,email_delivered,email_invalid,email_incorrect,send_email_internal,send_sms,sms_delivered,sms_incorrect,sms_failed,send_sms_internal,sms_incorrect_internal,mobile_app_notification_requested,send_mobile_app_notification,mobile_app_notification_received,first_open_mobile_app,mobile_app_resign_active,mobile_app_updated,mobile_app_crashed,mobile_app_iap,send_webhook_message,equity_delivered,equity_consume,cp_mms_event_send_mms,cp_mms_event_mms_delivered,cp_mms_event_mms_unsubscribe,cp_mms_event_mms_failed,cp_mms_event_mms_clicked,customer.event,event_group,open_site,open_page_by_id",
                "dateFrom": "any"
              },
              "category": "event.campaign",
              "to_string": "客户事件-参加营销活动 → [起止时间: 上线至今]"
            }
          ]
        }
      ],
      "version": 2
    },
    "contrastiveConditions": []
  }
]
```

```shell
curl 'https://uow-app.lingyue-digital.com/impala/query_campaign' \
  -H 'Connection: keep-alive' \
  -H 'sec-ch-ua: "Google Chrome";v="87", " Not;A Brand";v="99", "Chromium";v="87"' \
  -H 'sec-ch-ua-mobile: ?0' \
  -H 'User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 11_1_0) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/87.0.4280.88 Safari/537.36' \
  -H 'tenantId: 5' \
  -H 'Content-Type: application/json;charset=UTF-8' \
  -H 'Accept: application/json' \
  -H 'userId: 67' \
  -H 'X-Requested-With: XMLHttpRequest' \
  -H 'Origin: https://uow-app.lingyue-digital.com' \
  -H 'Sec-Fetch-Site: same-origin' \
  -H 'Sec-Fetch-Mode: cors' \
  -H 'Sec-Fetch-Dest: empty' \
  -H 'Referer: https://uow-app.lingyue-digital.com/application/dc/index.html' \
  -H 'Accept-Language: zh-CN,zh;q=0.9' \
  -H 'Cookie: _ga=GA1.2.148011979.1594710378; clientchoice=DesktopClient; _icla=9162087158361225326.749743063; c__utma=9162087158361225326.749743063.1492027403.1608796631.1608796631.1; _gid=GA1.2.1742449653.1609945934; acw_tc=2760828d16100131268988837eeb92e7f013a07ff7ab72eae50d418e1daea8; SESSION=59017b8c-68b9-46a5-bc65-2629c0535c62; _gat_gtag_UA_76633300_1=1' \
  --data-binary '{"measures":[{"name":"inbound","label":"统计-参与活动人数","category":"campaign_statistics","operator":"sum"}],"contrastiveConditions":[],"name":"所有分群","outboundEvents":"create_customer,upgrade_stage,downgrade_stage,change_owner,merge_customer,customer_wechat_unbinding,wechat_receive_reply,wechat_send_template_message,wechat_template_msg_delivered,wechat_send_subscribe_message,cashcoupon_sent,send_redpack,wechat_mass_send_message,wechat_mass_send_comment,cookie_mapped,session_start_from,session_stop_from,email_requested,email_delivered,email_invalid,email_incorrect,send_email_internal,send_sms,sms_incorrect,send_sms_internal,sms_incorrect_internal,mobile_app_notification_requested,send_mobile_app_notification,mobile_app_notification_received,first_open_mobile_app,mobile_app_resign_active,mobile_app_updated,mobile_app_crashed,mobile_app_iap,send_webhook_message,equity_delivered,equity_consume,cp_mms_event_send_mms,cp_mms_event_mms_delivered,cp_mms_event_mms_unsubscribe,cp_mms_event_mms_failed,cp_mms_event_mms_clicked,customer.event,event_group,open_site,open_page_by_id","filters":{"logicalOperator":"and","subFilters":[],"version":2},"widget_type":{"widget_type":"table","analytics_type":"campaign"},"dimensions":[{"name":"title","p_type":"Text","label":"活动名称","category":"campaign"}]}' \
  --compressed
```

```json
{
  "measures": [
    {
      "name": "inbound",
      "label": "统计-参与活动人数",
      "category": "campaign_statistics",
      "operator": "sum"
    }
  ],
  "contrastiveConditions": [],
  "name": "所有分群",
  "outboundEvents": "create_customer,upgrade_stage,downgrade_stage,change_owner,merge_customer,customer_wechat_unbinding,wechat_receive_reply,wechat_send_template_message,wechat_template_msg_delivered,wechat_send_subscribe_message,cashcoupon_sent,send_redpack,wechat_mass_send_message,wechat_mass_send_comment,cookie_mapped,session_start_from,session_stop_from,email_requested,email_delivered,email_invalid,email_incorrect,send_email_internal,send_sms,sms_incorrect,send_sms_internal,sms_incorrect_internal,mobile_app_notification_requested,send_mobile_app_notification,mobile_app_notification_received,first_open_mobile_app,mobile_app_resign_active,mobile_app_updated,mobile_app_crashed,mobile_app_iap,send_webhook_message,equity_delivered,equity_consume,cp_mms_event_send_mms,cp_mms_event_mms_delivered,cp_mms_event_mms_unsubscribe,cp_mms_event_mms_failed,cp_mms_event_mms_clicked,customer.event,event_group,open_site,open_page_by_id",
  "filters": {
    "logicalOperator": "and",
    "subFilters": [],
    "version": 2
  },
  "widget_type": {
    "widget_type": "table",
    "analytics_type": "campaign"
  },
  "dimensions": [
    {
      "name": "title",
      "p_type": "Text",
      "label": "活动名称",
      "category": "campaign"
    }
  ]
}
```
