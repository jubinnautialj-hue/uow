## iframe

### 1、分组列表https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/lists?x_tenant_id=2&page=1&rows=15
### URL GET 

### Request


### Response

```json
{
	"page": 1,
	"rows": [{
			"id": 932546229391403008,
			"version": 0,
			"autoUpdate": true,
			"dateCreated": "2021-03-10T08:02:53Z",
			"filters": null,
			"isStatic": true,
			"lastUpdated": "2021-03-10T08:02:53Z",
			"name": "FC0001",
			"sortBy": null,
			"total": 0,
			"isSystem": false,
			"deleted": false,
			"status": null,
			"ownerId": 3,
			"ownerName": "24",
			"description": "",
			"intervalType": null,
			"intervalValue": null,
			"intervalDescription": null,
			"deptCode": null,
			"path": null,
			"creatorId": 3,
			"creatorName": "24",
			"idStr": "932546229391403008",
			"segmentId": 1
		},
		{
			"id": 931244536557021184,
			"version": 2,
			"autoUpdate": true,
			"dateCreated": "2021-03-08T12:56:40Z",
			"filters": {
				"logicalOperator": "and",
				"subFilters": [{
					"logicalOperator": "and",
					"conditions": [{
						"parameter": {
							"differentList": true,
							"values": [],
							"operator": "in",
							"values2": [
								"884802590280329216",
								"884802829926082560",
								"884803242662373376"
							]
						},
						"property": "in",
						"description": {
							"property": "群组-在以下任意群组中",
							"constraint": {
								"descStr": "",
								"descArr": []
							},
							"value": "Text7-1，Text7-2，Text7-3"
						},
						"constraint": {},
						"category": "list",
						"to_string": "群组-在以下任意群组中 → Text7-1，Text7-2，Text7-3"
					}]
				}],
				"version": 2
			},
			"isStatic": false,
			"lastUpdated": "2021-03-09T10:01:08Z",
			"name": "复制_Text7",
			"sortBy": null,
			"total": 0,
			"isSystem": false,
			"deleted": false,
			"status": "processed",
			"ownerId": 3,
			"ownerName": "24",
			"description": null,
			"intervalType": "manual",
			"intervalValue": null,
			"intervalDescription": "手动",
			"deptCode": null,
			"path": null,
			"creatorId": 3,
			"creatorName": "24",
			"idStr": "931244536557021184",
			"segmentId": 2
		}
	],
	"records": 180,
	"total": 12
}
```

### 2、分组列表https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/queryByFolder?x_tenant_id=2&page=1&rows=15
### URL POST 

### Request


### Response

```json
{
	"page": 1,
	"rows": [{
			"id": 932546229391403008,
			"version": 0,
			"autoUpdate": true,
			"dateCreated": "2021-03-10T08:02:53Z",
			"filters": null,
			"isStatic": true,
			"lastUpdated": "2021-03-10T08:02:53Z",
			"name": "FC0001",
			"sortBy": null,
			"total": 0,
			"isSystem": false,
			"deleted": false,
			"status": null,
			"ownerId": 3,
			"ownerName": "24",
			"description": "",
			"intervalType": null,
			"intervalValue": null,
			"intervalDescription": null,
			"deptCode": null,
			"path": null,
			"creatorId": 3,
			"creatorName": "24",
			"idStr": "932546229391403008",
			"segmentId": 1
		},
		{
			"id": 931244536557021184,
			"version": 2,
			"autoUpdate": true,
			"dateCreated": "2021-03-08T12:56:40Z",
			"filters": {
				"logicalOperator": "and",
				"subFilters": [{
					"logicalOperator": "and",
					"conditions": [{
						"parameter": {
							"differentList": true,
							"values": [],
							"operator": "in",
							"values2": [
								"884802590280329216",
								"884802829926082560",
								"884803242662373376"
							]
						},
						"property": "in",
						"description": {
							"property": "群组-在以下任意群组中",
							"constraint": {
								"descStr": "",
								"descArr": []
							},
							"value": "Text7-1，Text7-2，Text7-3"
						},
						"constraint": {},
						"category": "list",
						"to_string": "群组-在以下任意群组中 → Text7-1，Text7-2，Text7-3"
					}]
				}],
				"version": 2
			},
			"isStatic": false,
			"lastUpdated": "2021-03-09T10:01:08Z",
			"name": "复制_Text7",
			"sortBy": null,
			"total": 0,
			"isSystem": false,
			"deleted": false,
			"status": "processed",
			"ownerId": 3,
			"ownerName": "24",
			"description": null,
			"intervalType": "manual",
			"intervalValue": null,
			"intervalDescription": "手动",
			"deptCode": null,
			"path": null,
			"creatorId": 3,
			"creatorName": "24",
			"idStr": "931244536557021184",
			"segmentId": 2
		}
	],
	"records": 180,
	"total": 12
}
```




### 3、根据分组id查询详情
### URL GET https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/lists/747594946793472000

### Request


### Response

```json
{
	"id": 825305399484798976,
	"idStr": "825305399484798976",
	"name": "vWaimZJb",
	"isStatic": true,
	"autoUpdate": true,
	"filters": null,
	"isSystem": false,
	"sortBy": null,
	"dateCreated": "2020-10-13T08:54:30Z",
	"lastUpdated": "2020-10-13T08:55:28Z",
	"total": 0,
	"status": "processed",
	"segmentStatus": "processing",
	"description": "",
	"intervalType": null,
	"intervalValue": null,
	"intervalDescription": null
}
```

### 4、分组保存
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/save

### Request
```json


```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```
### 5、Vehicle列表
### URL GET https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/goods/list?rows=10&page=1&q=&needTotal=true



### Response

```json

```


### 6、Vehicle列表
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/goods/list/queryByFolder?rows=10&page=1&q=&needTotal=true



### Response

```json

```

### 7、Vehicle根据id查询详情
### URL GET https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/goods/list/123456



### Response

```json
{
	"status": "Created",
	"lastUpdated": "2020-09-08T10:04:59Z",
	"total": 0,
	"dateCreated": "2020-09-08T10:04:59Z",
	"isStatic": true,
	"name": "BWM 车辆群组",
	"filter": null,
	"id": 46
}
```

### 8、Vehicle保存
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/uow-cdp-iframe/goods/list/save

### Request
```json


```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```