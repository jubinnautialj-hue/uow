import React from 'react';
import { Input, Button } from '@convertlab/c-design';
import { DIALOG_TYPE } from './constants';
import { dialog } from '@convertlab/ui-common';
import './DictionaryEditor.less';
const { InsertVariableDialog } = dialog;
export default class DictionaryEditor extends React.Component {
	constructor(props) {
		super(props);
		this.state = {
			entries: Object.entries(props.value),
			showInsertVarModal: true
		};
	}
	addCustomerProp = key => () => {
		const { showDialog } = this.props;
		showDialog(DIALOG_TYPE.CUSTOMER_PROPS, {
			insert: text => {
				const v = this.state.value.slice(0);
				v[key][2] = text;
				this.onChange(v);
			},
			enabledTypes: ['customer', 'event', 'value_tag'],
		});
	};
	render() {
		console.log(this.props, 'pppp')
		const { showInsertVarModal } = this.state;
		return <div className="dictionary-editor">
			{
				this.state.entries.map((entry, i) => {
					var [key, value] = entry;
					return <div className="dictionary-editor-entry">
						<Input value={key} placeholder="键"
							onChange={e => {
								entry[0] = e.target.value;
								this.setState(this.state);
								this.props.onChange(Object.fromEntries(this.state.entries));
							}}
						/>
						:
						<Input value={value} placeholder="值"
							onChange={e => {
								entry[1] = e.target.value;
								this.setState(this.state);
								this.props.onChange(Object.fromEntries(this.state.entries));
							}}
						/>
						{this.props.isShowUserButton && (
							<Button
								tooltip="插入客户属性"
								icon="user"
								type="link"
								onClick={this.addCustomerProp(i)}
							></Button>
						)}
						<Button type="link" icon="delete" danger
							onClick={() => {
								this.state.entries.splice(i, 1);
								this.setState(this.state);
								this.props.onChange(Object.fromEntries(this.state.entries));
							}}
						/>
					</div>;
				})
			}
			<Button type="link" icon="plus-circle" primary
				onClick={() => {
					this.state.entries.push(['', '']);
					this.setState(this.state);
				}}
			>添加</Button>
		</div>;
	}
}
