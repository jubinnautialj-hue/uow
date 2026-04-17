## xCC Campaign

### 1、保存模板
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template

### Request
```json
{
    "uuid":"",
    "groupId":"",//所属分组id   数值
    "vinsListId":"", //车机群组id 数值
    "vinsListName":"",//车机群组名称 字符
    "imgUrl":"",//图片上传路径 字符
    "type":"", //'service', 'contract', 'product' 字符
    "title":"",//标题 字符
    "text":"",//内容 字符
    "isCall":"",//开关 布尔true false
    "callValue":"",//电话 字符
    "shortText":"",//内容 字符
    "visibleFrom":"",//开始时间 字符
    "visibleTo":"",//结束时间 字符
    "status":"", //'PLANNED', 'ACTIVE', 'DELETED', 'EXPIRED' 字符
    "dateCreated":"",//创建时间 字符
    "lastUpdated":"",//修改时间 字符
    "imgMeta":"",
    "campaignMeta":""
}
```

### Response

```json
{
    "code": {
        "errcode": 0,
        "errmsg": "success"
    }
}
```

### 2、模板列表
### URL GET https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/templates?keyWord=123&groupId=1&page=1&rows=10

### Request
```json

   ```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success",
    "data": {
        "rows": [
            {
                "id": 2,
                "tenantId": 2,
                "uuid": "123",
                "vinsListId": 1,
                "vinsListName": "test",
                "imgUrl": null,
                "type": "service",
                "title": "1",
                "text": "2",
                "isCall": null,
                "callValue": null,
                "shortText": "3",
                "visibleFrom": null,
                "visibleTo": null,
                "status": "PLANNED",
                "imgMeta": null,
                "campaignMeta": null,
                "dateCreated": "2021-02-04T03:38:38Z",
                "lastUpdated": "2021-02-04T03:38:38Z",
                "downloads": null,
                "opens": null,
                "actionsTaken": null,
                "deletions": null,
                "vinsTotal": null,
                "creatorId": null,
                "creator": null
            },
            {
                "id": 1,
                "tenantId": 2,
                "uuid": "123",
                "vinsListId": 1,
                "vinsListName": "test",
                "imgUrl": null,
                "type": "service",
                "title": "1",
                "text": "2",
                "isCall": null,
                "callValue": null,
                "shortText": "3",
                "visibleFrom": null,
                "visibleTo": null,
                "status": "PLANNED",
                "imgMeta": null,
                "campaignMeta": null,
                "dateCreated": "2021-02-04T03:36:53Z",
                "lastUpdated": "2021-02-04T03:36:53Z",
                "downloads": null,
                "opens": null,
                "actionsTaken": null,
                "deletions": null,
                "vinsTotal": null,
                "creatorId": null,
                "creator": null
            }
        ],
        "records": 2
    }
}
```
### 3、图片上传
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/xcc/upload/campaign/image/upload

### Request
```json
{
}
```

### Response

```json
{
	"state": "success",
	"size": 5993,
	"uuid": "c776b65b-dcc7-42bb-b33f-54fc0b9c94b4",
	"url": "https://mybmwclub-media-dev.bmw-emall.cn/bocc-dev/default/banner/e29c5119-db49-42ef-822c-99df60d4f708.jpg"
}
```

### 4、修改模板
### URL PUT https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template/123456

### Request
```json
{
    "uuid":"",
    "groupId":"",//所属分组id
    "vinsListId":"", //车机群组id
    "vinsListName":"",//车机群组名称
    "imgUrl":"",//图片上传路径
    "type":"", //'service', 'contract', 'product'
    "title":"",//标题
    "text":"",//内容
    "isCall":"",//开关
    "callValue":"",//电话
    "shortText":"",//内容
    "visibleFrom":"",//开始时间
    "visibleTo":"",//结束时间
    "status":"", //'PLANNED', 'ACTIVE', 'DELETED', 'EXPIRED'
    "dateCreated":"",//创建时间
    "lastUpdated":"",//修改时间
    "imgMeta":"",
    "campaignMeta":""
}
   ```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```

### 5、根据id查询指定模板
### URL GET https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template/123456

### Response

```json
{
    "errcode": 0,
    "errmsg": "success",
    "data": {
        "id": 1,
        "dateCreated": "2021-02-04T06:20:02Z",
        "groupId": -1,
        "visibleTo": null,
        "uuid": "456",
        "lastUpdated": "2021-02-04T06:28:59Z",
        "callValue": null,
        "campaignMeta": null,
        "text": "2",
        "vinsListName": "test",
        "shortText": "3",
        "title": "1",
        "tenantId": 2,
        "vinsListId": 1,
        "imgMeta": null,
        "creatorId": null,
        "type": "service",
        "visibleFrom": null,
        "status": "PLANNED",
        "imgUrl": null,
        "creator": null,
        "isCall": null
    }
}
```
### 6、模板删除
### URL DELETE https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template/123456


### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```

### 7、模板提交
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template/submit/123456


### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```

### 8、模板撤回
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template/withdraw/123456


### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```

### 9、模板添加至分组
### URL POST https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/template/changeGroup

### Request
```json
{
"groupId": "279",
"templateIds": [14, 136, 138, 139, 140, 142, 143, 144, 145, 155]
}
   ```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success"
}
```


### 10、群发列表
### URL GET https://uow-dev-app.lingyue-digital.com/dynamic/xcc/campaign/statistics?keyWord=123&page=1&rows=10

### Request
```json

```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success",
    "data": {
        "rows": [
            {
                "id": 1,
                "tenantId": 2,
                "templateId": 2,
                "uuid": "2",
                "vinsListId": 2,//车机群组id
                "vinsListName": "2",//车机群组名称
                "vinsTotal": 2,
                "type": "2", //'service', 'contract', 'product'
                "title": null,//标题
                "text": "2", //内容
                "shortText": "2",//内容
                "visibleFrom": "2021-02-27T15:24:44Z",//开始时间
                "visibleTo": "2021-02-05T15:24:48Z",//结束时间
                "status": null,
                "downloads": null,
                "opens": null,
                "actionsTaken": null,
                "deletions": null,
                "lastUpdated": "2021-02-05T15:24:15Z",
                "dateCreated": "2021-02-05T15:24:13Z"
            }
        ],
        "records": 1
    }
}
```

### 11、产品分组列表
### URL GET https://uow-dev-app.lingyue-digital.com/folder/list?type=xcc


### Response

```json
[{
	"id": 206,
	"name": "aaa",
	"parent": 0,
	"dateCreated": "2020-08-05T08:49:06Z",
	"lastUpdated": "2020-08-05T08:49:06Z",
	"contents": ["13", "16", "22", "23", "24", "25", "30", "48", "49"]
}, {
	"id": 209,
	"name": "测试分组",
	"parent": 0,
	"dateCreated": "2020-08-12T09:13:26Z",
	"lastUpdated": "2020-08-12T09:13:26Z",
	"contents": ["136", "138", "139", "14", "140", "142", "143", "144", "145", "146", "147", "155", "56"]
}, {
	"id": 214,
	"name": "可用模板-勿删",
	"parent": 0,
	"dateCreated": "2020-08-31T08:45:38Z",
	"lastUpdated": "2020-08-31T08:45:38Z",
	"contents": ["111", "112", "119", "120", "85", "86", "90", "92", "96"]
}, {
	"id": 279,
	"name": "请问请问",
	"parent": 0,
	"dateCreated": "2020-11-17T02:19:02Z",
	"lastUpdated": "2020-11-17T02:19:02Z",
	"contents": []
}, {
	"id": 280,
	"name": "胜多负少",
	"parent": 0,
	"dateCreated": "2020-11-17T07:28:47Z",
	"lastUpdated": "2020-11-17T07:28:47Z",
	"contents": []
}]
```

### 12、产品分组创建
### URL POST https://uow-dev-app.lingyue-digital.com/folder/create

### Request
```json
{
"name": "请问请问",
"parent": 0,
"type": "xcc"
}
```

### Response

```json
{
	"id": 280,
	"ownerId": 111,
	"dateCreated": "2020-11-17T07:28:47Z",
	"creatorId": 111,
	"lastUpdated": "2020-11-17T07:28:47Z",
	"name": "胜多负少",
	"type": "xcc",
	"deptCode": null,
	"createdBy": "atest01",
	"creatorName": "atest01",
	"parent": 0
}
```

### 13、产品将模板添加至分组
### URL POST https://uow-dev-app.lingyue-digital.com/folder/addToFolder

### Request
```json
{
"contents": [14, 136, 138, 139, 140, 142, 143, 144, 145, 155],
"folderId": 279,
"type": "xcc"
}
```

### Response

```json
{
    "errcode": 0,
    "errmsg": "success",
    "data": {
        "groupId": "2"
    }
}
```

