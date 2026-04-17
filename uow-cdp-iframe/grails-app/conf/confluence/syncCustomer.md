## CDP -> UOW 客户信息同步

### 1、CdpSyncCustomerConsumer: 接收群组圈选完成通知

```markdown
1、从cdp-uow-cdmid-change topic

2、保存sync_customer_task任务
[segmentId:"uow-123", segment_count:12345,status: "INIT"]

3、调用CDP接口 9.1.根据segmentId下载人群包

4、更新sync_customer_task任务
[status:"已下载", path:"sync_customer/2021-03-03/customer_2021-03-03.csv"]

5、segmentId Mapping
[list: 941093163794245632]
```

```json
{
  "data": [
    {
      "msgType": "SEGMENT",
      "segmentId": "uow-123",
      "status": "COMPUTE_SUCCESS",
      "count": 12345
    }
  ]
}
```

### 2、FileJob: 处理任务

```markdown
1、读取文件，发送数据[uow-sync-cdmid], 12345条数据，分13次发送到kafka

2、更新sync_customer_task任务 [status:"发送完成", segment_idx:13, segment_row:1000]
```

```json
{
  "segmentId": "uow-123",
  "listId": 941093163794245632,
  "idx": 3,
  "row": 1000,
  "data": [
    "cad17b8b76757d305c71ca22dadc3430@4",
    "8dc34936d504a464a1e2329e43cd9f66@4"
  ]
}
```

### 3、UowSyncCustomerConsumer: 处理任务

```markdown
1、获取uow attribute meta mapping

2、调用CDP接口 6.5.批次获取用户属性: 对应UOW attribute

3、调用CDP接口 7.2.批量用户列表指定系统的id: 对应UOW identity

4、PUT /v2/customers/bulkAdd, success++, failed++

    4.1 保存失败用户

5.1、从静态群组中移除用户
5.2、批量加入静态群组

6.1、更新sync_customer_task任务 [idx:3, count: +success]

    6.1.1保存sync_customer_task_log子任务

6.2、更新sync_customer_task任务 segment_idx == idx [idx:13, count: +success, status:"同步完成"]

    6.2.1保存sync_customer_task_log子任务

7、更新智能群组状态: 圈选完成【？】
```