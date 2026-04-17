## xCC Use Case

## Create Campaign

### 1、Upload image file

```shell
curl -L -X POST "https://xcc-campaigns-cn-e2e.cnap-19-cc-prod.bmwgroup.net/campaigns/api/v2/image-infos" -H "Content-Type:multipart/form-data" -H "authorization: Basic Y2RwX2NuX2UyZTpqMzlkI2pOYjQma2RsM0Fl" -F "imageFile=@/home/uowdev/xcc.jpg" -k
```

### Response

```json
{
  "id": 523,
  "name": "xcc.jpg",
  "modificationDate": 1612170553640,
  "status": "NEW"
}
```

### 2、Campaign Service Information

```shell
curl -X POST "https://xcc-campaigns-cn-e2e.cnap-19-cc-prod.bmwgroup.net/campaigns/api/v2/campaigns/serviceinformation" -H "accept: application/json" -H "authorization: Basic Y2RwX2NuX2UyZTpqMzlkI2pOYjQma2RsM0Fl" -H "Content-Type: application/json" -d "{
  "startDate": 1611590400000,
  "endDate": 1619971200000,
  "shortText": "Campaign Title v1",
  "imageInfo": {
    "id": 690,
    "name": "xcc-01.jpg",
    "modificationDate": 1614744122933,
    "status": "NEW"
  },
  "commandButtons": [
    {
      "command": "4008006666",
      "type": "CALL"
    }
  ],
  "defaultLanguage": "zh_CN",
  "languages": {
    "zh_CN": {
      "text": "UOW Testing text v1",
      "title": "UOW Testing title v1"
    }
  }
}" -k
```

### Request

```json
{
  "startDate": 1611590400000,
  "endDate": 1619971200000,
  "shortText": "Campaign Title v1",
  "imageInfo": {
    "id": 690,
    "name": "xcc-01.jpg",
    "modificationDate": 1614744122933,
    "status": "NEW"
  },
  "commandButtons": [
    {
      "command": "4008006666",
      "type": "CALL"
    }
  ],
  "defaultLanguage": "zh_CN",
  "languages": {
    "zh_CN": {
      "text": "UOW Testing text v1",
      "title": "UOW Testing title v1"
    }
  }
}
```

### Response

```json
{
  "id": 717,
  "startDate": 1611590400000,
  "modificationDate": 1612173040909,
  "endDate": 1614268800000,
  "size": 68971,
  "status": "ACTIVE",
  "deleted": false,
  "category": "SERVICE_INFORMATION",
  "tags": [],
  "createdBy": "cdp_cn_e2e",
  "modifiedBy": "cdp_cn_e2e",
  "shortText": "Campaign Title",
  "imageInfo": {
    "id": 523,
    "name": "xcc.jpg"
  },
  "commandButtons": [
    {
      "id": 635,
      "command": "4008006666",
      "type": "CALL"
    }
  ],
  "defaultLanguage": "zh_CN",
  "languages": {
    "zh_CN": {
      "id": 652,
      "text": "UOW Testing text",
      "title": "UOW Testing title"
    }
  }
}
```

### 3、Add VINs

```shell
curl -X POST "https://xcc-campaigns-manager-cn-e2e.cnap-19-cc-prod.bmwgroup.net/cmgr/api/v1/vininfos/campaign" -H "accept: application/json" -H "authorization: Basic Y2RwX2NuX2UyZTpqMzlkI2pOYjQma2RsM0Fl" -H "Content-Type: application/json" -d "{ \"campaignId\": 717, \"vinsNumber\":[\"LBV21AF00MSY75640\",\"LBV6P4102LMS03106\"]}" -k
```

### Request

```json
{
  "campaignId": 740,
  "vinsNumber": [
    "LBV21AF00MSY75640",
    "LBV6P4102LMS03106"
  ]
}
```

### Response

```json
{
  "amountVinsInRequest": 1,
  "amountAddedVins": 1,
  "amountAllAssignedActiveVinsToCampaign": 1,
  "amountAllAssignedDeactiveVinsToCampaign": 0,
  "warnings": []
}
```

### 4、campaign statistics

```shell
curl -H "authorization: Basic Y2RwX2NuX3Byb2Q6SzJOJmRzYSNVajNMOEprMw==" -k "https://xcc-statistics-cn-prod.cnap-19-cc-prod.bmwgroup.net/statistics/api/v1/vities/conversion-rates/417"
```

```json
{
  "campaignUniqueOpenCount": 2,
  //open
  "callButtonPerCampaignDownloadPercent": "0%",
  "callButtonClickNumber": 0,
  //actions taken
  "campaignDownloadNumber": 37111,
  //total
  "campaignDeletedByUserID5And6Number": 2
  //deletions
}
```

### 5、customer service notification

```shell
curl -X POST "https://xcc-campaigns-cn-e2e.cnap-19-cc-prod.bmwgroup.net/campaigns/api/v2/customernotification/servicenotification" -H "accept: application/json" -H "authorization: Basic Y2RwX2NuX2UyZTpqMzlkI2pOYjQma2RsM0Fl" -H "Content-Type: application/json" -d "{ \"startDate\": 1611590400000, \"endDate\": 1614268800000, \"shortText\": \"Campaign Title\", \"imageInfo\": { \"id\": 523, \"name\": \"xcc.jpg\" }, \"commandButtons\": [ { \"command\": \"4008006666\", \"type\": \"CALL\" } ], \"vin\": \"WBA6V7105M5R84271\", \"defaultLanguage\": \"zh_CN\", \"languages\": { \"zh_CN\": { \"text\": \"UOW Testing text\", \"title\": \"UOW Testing title\" } }}"
```

```json
{
  "startDate": 1611590400000,
  "endDate": 1614268800000,
  "shortText": "Campaign Title",
  "imageInfo": {
    "id": 523,
    "name": "xcc.jpg"
  },
  "commandButtons": [
    {
      "command": "4008006666",
      "type": "CALL"
    }
  ],
  "vin": "WBA6V7105M5R84271",
  "defaultLanguage": "zh_CN",
  "languages": {
    "zh_CN": {
      "text": "UOW Testing text",
      "title": "UOW Testing title"
    }
  }
}
```

### 6、query campaign

```shell
curl  -X GET -H "accept: application/json" -H "authorization: Basic Y2RwX2NuX2UyZTpqMzlkI2pOYjQma2RsM0Fl" -k "https://xcc-campaigns-cn-e2e.cnap-19-cc-prod.bmwgroup.net/campaigns/api/v2/campaigns/serviceinformation/767"
```

### 7、delete campaign

```shell
curl -X DELETE "https://xcc-campaigns-cn-e2e.cnap-19-cc-prod.bmwgroup.net/campaigns/api/v2/campaigns/serviceinformation/767" -H "accept: application/json" -H "authorization: Basic Y2RwX2NuX2UyZTpqMzlkI2pOYjQma2RsM0Fl" -k
```
