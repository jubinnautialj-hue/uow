## User Dashboard

## 可触达用户

### URL Get http://localhost:8001/user/all

### Response

```json
{
  "status": 200,
  "message": "",
  "data": [
    {
      "overall": 5511756,
      "wechat": 225,
      "mybmw": 17,
      "sms_mms": 2395604
    }
  ],
  "records": 0,
  "total": 0
}
```

### URL Get http://localhost:8001/overall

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
-H 'Cookie: _ga=GA1.2.148011979.1594710378; clientchoice=DesktopClient; _gid=GA1.2.770113051.1606718013; acw_tc=2f624a4b16069780049426465e6110caed49b2695680c956d777dca5ecd0d1; SESSION=9e02edb9-ae9d-429a-b724-9b765f13c1ef' \
--data-binary '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}' \
--compressed
````

### Request Payload

```json
{
  "udo": {
    "objId": "customer",
    "tableName": "customer",
    "columnName": "customer_id"
  },
  "measures": [
    {
      "name": "customer",
      "label": "人数总和",
      "category": "customer",
      "operator": "sum"
    }
  ],
  "contrastiveConditions": [],
  "name": "所有人",
  "filters": {
    "logicalOperator": "and",
    "subFilters": [],
    "version": 2
  },
  "widget_type": {
    "widget_type": "num",
    "analytics_type": "customer"
  },
  "dimensions": []
}
```

### Response

```json
{
	"errorCode": 0,
	"errorMsg": "success",
	"data": {
		"overall": 5511756,
		"wechat": 225,
		"mybmw": 17,
		"sms_mms": 2395604
	}
}
```

## Wechat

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
-H 'Cookie: _ga=GA1.2.148011979.1594710378; clientchoice=DesktopClient; _gid=GA1.2.770113051.1606718013; acw_tc=2f624a4b16069780049426465e6110caed49b2695680c956d777dca5ecd0d1; SESSION=9e02edb9-ae9d-429a-b724-9b765f13c1ef' \
--data-binary '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}' \
--compressed
````

## My BMW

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
  --data-binary '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"attr30","property_type":"Text","description":{"property":"客户属性-usid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","cdpColumn":"attr30","to_string":"客户属性-usid → 不为空"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}' \
  --compressed
````

## SMS+MMS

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
  --data-binary '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"mobile","property_type":"String","description":{"property":"客户属性-手机号码","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","to_string":"客户属性-手机号码 → 不为空"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}' \
  --compressed
````



