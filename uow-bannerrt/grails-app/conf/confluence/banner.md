## xCC Campaign

### 1、获取token

### URL https://uow-dev-api.lingyue-digital.com/v2/oauth2/token?grant_type=client_credentials&app_id=cl0319175b682d393&secret=e17d386280a88d4cbc10837fd15ff6296ea022ba

### 2、banner资源列表

### URL GET https://10.76.240.231:18023/api/get?banner=63fd82d&user_type=c_gcid&channel=MyBMW

```shell
curl -XGET -H "Content-type:application/json" 'http://10.76.240.231:18023/api/get?banner=63fd82d&user_type=c_gcid&channel=MyBMW&x_tenant_id=2' -H 'access_token:142642f74fb2903c8ff562f5b5cb2a86' -H 'user_id:76a25125-556e-438f-906a-267fbe548e95' 
```

```json
{
  "totalCount": 1,
  "result": [
    {
      "fileUrl": "https://mybmwclub-media-dev.bmw-emall.cn/bocc-dev/default/banner/0d9309ab-d9c7-43f4-8542-e3b782508766.jpg",
      "fileType": 1,
      "bannerFileTitle": "版本",
      "index": 0,
      "link": "https://www.bmw.com.cn/zh/index.html",
      "extra": {},
      "customProperty": {
        "AppVersion": "1.2.0",
        "AppVersionRequired": ">=",
        "linkType": "1"
      }
    }
  ]
}
```

