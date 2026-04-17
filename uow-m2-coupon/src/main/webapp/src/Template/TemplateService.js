import MmsService from '../services/mms';

var TemplateService = {
	async get(id) {
		var response = (await MmsService.getTemplate(id))[0];
		response.content = JSON.parse(response.content);
		return this.convert.in(response);
	},
	async save(template,channelType) {
		console.log(template)
		var method = template.id != undefined ? 'update' : 'create';
		var response = await MmsService[`${method}Template`](this.convert.out(template),channelType);
			if(response.mmsTemplate&&response.mmsTemplate.id) {
				template.id = response.mmsTemplate.id;
			}
		console.log(template)
		return template;
	},
	convert: {
		in: data => {
			data.content.pages.splice(data.content.pages.length - 1);	// remove TD退订 
			return {
				id: data.id,
				name: data.name,
				signature: data.sign,
				campaignUuid: data.campaignUuid,
				type: data.type,
				subject: data.content.subject,
				template: data.template,
				templateId: data.templateId,
				content: data.content.pages
					.map(page => page.page)
					.map(page => ({
						type: page.text != undefined ? 'text' : 'picture',
						value: page.text != undefined ?
							page.text :
							`data:image/${page.img.type};base64,${page.img.val}`
					})),
				status: data.status,
				url: data.url
			};
		},
		out: data => {
			var data = {
				id: data.id,
				name: data.name,
				sign: data.signature,
				campaignUuid: data.campaignUuid,
				type: data.type,
				content: {
					subject: data.subject,
					pages: data.content
						.map(
							content =>
								content.type == 'text' ?
									{ text: content.value } :
                  content.type == 'surl' ?
      						{ surl: content.value }:
									(([, type, val]) => ({
										img: {
											type: type,
											val: val
										}
									}))(
										content.value.match(/^data:image\/(\w+);base64,(.*)$/)
									)
						)
						.map(page => ({ page: page }))
				},
				template: data.template,
				templateId: data.templateId,
				meta: data.meta,
				status: data.status,
				url: data.url
			};
			data.content.pages.push({ page: { text: "TD退订" } });
			return data;
		}
	}
};

export default TemplateService;
