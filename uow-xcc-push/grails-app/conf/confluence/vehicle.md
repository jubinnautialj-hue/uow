## xCC Campaign

### 1、批量取数

### URL POST http://10.76.242.81:8192/dataExtractTasks?x_tenant_id=2

```shell
curl -XPOST -H 'x_tenant_id: 2' -H "Content-type: application/json" -d '{
  "tenantId": 2,
  "pageSize": 2000,
  "dataTopic": "uow-vehicle-mass-send-v1",
  "taskType": "externalCustomerExtractor",
  "trackStatus": true,
  "taskDef": {
    "segment": {
      "type": "goods",
      "listId": 99
    },
    "fields": {
      "goods": [
        "productId",
        "id",
        "uuid",
        "category",
        "brand",
        "c_carage",
        "dateCreate"
      ],
      "customer":["id"]
    }
  }
}' 'http://10.76.241.167:8192/dataExtractTasks?x_tenant_id=2'
```

### Request

```json
{
  "tenantId": 2,
  "pageSize": 2000,
  "dataTopic": "uow-vehicle-mass-send-v1",
  "taskType": "externalCustomerExtractor",
  "trackStatus": true,
  "taskDef": {
    "segment": {
      "type": "goods",
      "listId": 99
    },
    "constrains": {
    },
    "fields": {
      "goods": [
        "productId",
        "id",
        "uuid",
        "category",
        "brand",
        "c_carage",
        "dateCreate"
      ],
      "customer": [
        "id"
      ]
    }
  }
}
```

### Response

```json
{
  "success": true,
  "taskId": "2fa94ecb282a4ff6bc46a9da6d391168"
}
```

```json
{
  "totalRecords": 27519,
  "rows": [
    {
      "goods.uuid": "1db40d17d7d5f9500b5d2358ca6d9cb9@420190427000000",
      "id": "1"
    },
    {
      "goods.uuid": "4117258554eba99275e7f42b42780958@420180725000000",
      "id": "2"
    }
  ],
  "records": 465,
  "tenantId": 2,
  "taskId": "c33c93f9e69c455e911e155d17832b30",
  "requestId": "b15e77ca349b41008f3336f2660f6556",
  "upstream": "spark_customer_extractor"
}
```

### 2、查询task

### URL GET http://10.76.242.81:8192/dataExtractTasks/{uuid}?x_tenant_id={id}

```shell
curl -XGET 'http://10.76.241.167:8192/dataExtractTasks/c33c93f9e69c455e911e155d17832b30?x_tenant_id=2'
```

```json
{
  "totalRecords": 2,
  "taskType": "externalCustomerExtractor",
  "lastUpdated": "2021-03-05T00:51:15Z",
  "status": "finished",
  "uuid": "2fa94ecb282a4ff6bc46a9da6d391168",
  "failedMsg": null,
  "processedRecords": 2,
  "dateCreated": "2021-03-05T00:50:22Z",
  "taskDef": {
    "segment": {
      "listId": 99,
      "type": "goods"
    },
    "constrains": {},
    "fields": {
      "goods": [
        "productId",
        "id",
        "uuid",
        "category",
        "brand",
        "c_carage",
        "dateCreate"
      ],
      "customer": [
        "id"
      ]
    }
  }
}
```

```json
{
  "tenantId": 2,
  "pageSize": 2000,
  "dataTopic": "uow-vehicle-mass-send-v1",
  "taskType": "externalCustomerExtractor",
  "trackStatus": true,
  "taskDef": {
    "segment": {
      "type": "goods",
      "listId": 99
    },
    "fields": {
      "goods": [
        "productId",
        "id",
        "uuid",
        "category",
        "brand",
        "c_carage",
        "dateCreate"
      ],
      "customer": [
        "id"
      ]
    }
  }
}
```

```json
{
  "callButtonPerCampaignDownloadPercent": "33.33%",
  "callButtonClickNumber": 1,
  "campaignDownloadNumber": 3,
  "campaignDeletedByUserID5And6Number": 0,
  "campaignUniqueOpenCount": 2
}
```

```json
[
  {
    "gcid": "6a31fbc1-6fd4-484c-b4e6-0efb39a8cd1e",
    "msgTitle": "Winter tire activity",
    "msgDetail": "Dear Miss Ma，please check the exclusive Joy coins.",
    "msgTitleEn": "",
    "msgDetailEn": "",
    "redirectUrl": "bmw://connected/vehicle/",
    "msgType": "1",
    "agentType": 0,
    "agentVersion": "1.1"
  },
  {
    "gcid": "133e594d-494c-4a5c-9e50-95c4e76d6d59",
    "msgTitle": "Winter tire activity",
    "msgDetail": "Dear Miss Ma，please check the exclusive Joy coins.",
    "msgTitleEn": "",
    "msgDetailEn": "",
    "redirectUrl": "bmw://connected/vehicle/",
    "msgType": "1",
    "agentType": 0,
    "agentVersion": "1.1"
  }
]
```