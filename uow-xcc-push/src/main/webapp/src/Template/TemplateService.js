import MmsService from '../services/mms';

var TemplateService = {
	async get(id) {
		var response = (await MmsService.getTemplate(id));
		return this.convert.in(response.data);
	},
	async save(template, id) {
		var method = id ? 'update' : 'create';
		var response = await MmsService[`${method}Template`](this.convert.out(template), id);
		return response;
		// if (response.mmsTemplate && response.mmsTemplate.id) {
		// 	template.id = response.mmsTemplate.id;
		// }
	},
	convert: {
		in: data => {
			return {
				creator: data.creator,
				callValue: data.callValue,
				campaignMeta: data.campaignMeta,
				creatorId: data.creatorId,
				dateCreated: data.dateCreated,
				id: data.id,
				groupId: data.groupId,
				imgMeta: data.imgMeta,
				imgUrl: data.imgUrl,
				isCall: data.isCall,
				shortText: data.shortText,
				status: data.status,
				lastUpdated: data.lastUpdated,
				tenantId: data.tenantId,
				text: data.text,
				title: data.title,
				type: data.type,
				uuid: data.uuid,
				name: data.name,
				vinsListName: data.vinsListName,
				visibleFrom: data.visibleFrom,
				visibleTo: data.visibleTo
			};
		},
		out: data => {
			var data = {
				creator: data.creator,
				callValue: data.callValue,
				campaignMeta: data.campaignMeta,
				creatorId: data.creatorId,
				dateCreated: data.dateCreated,
				id: data.id,
				groupId: data.groupId,
				imgMeta: data.imgMeta,
				imgUrl: data.imgUrl,
				isCall: data.isCall,
				shortText: data.shortText,
				status: data.status,
				lastUpdated: data.lastUpdated,
				tenantId: data.tenantId,
				text: data.text,
				title: data.title,
				type: data.type,
				uuid: data.uuid,
				name: data.name,
				vinsListName: data.vinsListName,
				visibleFrom: data.visibleFrom,
				visibleTo: data.visibleTo
			};
			return data;
		}
	}
};

export default TemplateService;
