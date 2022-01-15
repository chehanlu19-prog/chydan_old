<template>
	<!-- 添加或修改菜单对话框 -->
	<el-dialog :title="!form.deptId ? '新增': '修改'" :visible.sync="visible">
		<el-form ref="dataForm" :model="form" :rules="rules" label-width="80px">
			<el-row>
				<el-col>
					<el-form-item label="机构类型" prop="organType">
						<el-select v-model="form.organType" clearable placeholder="请选择" @change="getOrgan">
							<el-option v-for="item in organTypeList" :key="item.value" :label="item.label"
								:value="item.value"  />
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col>
					<el-form-item label="选择机构" prop="organId">
            <el-select v-model="form.organId" clearable placeholder="请选择" @change="selectFunction">
            	<el-option v-for="item in options" :key="item.organId" :label="item.name"
            		:value="item.organId" />
            </el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col>
					<el-form-item label="上级部门">
						<treeselect v-model="form.parentId" :options="deptOptions" :normalizer="normalizer"
							:show-count="true" placeholder="选择上级部门" />
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="部门名称" prop="name">
				<el-input v-model="form.name" placeholder="请输入部门名称" />
			</el-form-item>
      <el-form-item label="部门类型" prop="deptType">
        <el-select v-model="form.deptType" clearable placeholder="请选择">
          <el-option v-for="item in deptTypeList" :key="item.value" :label="item.label"
                     :value="item.value" />
        </el-select>
      </el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input-number v-model="form.sort" controls-position="right" :min="0" />
			</el-form-item>
		</el-form>
		<div slot="footer" class="dialog-footer">
			<el-button type="primary" @click="dataFormSubmit">确 定</el-button>
			<el-button @click="visible = false">取 消</el-button>
		</div>
	</el-dialog>
</template>

<script>
	import {
		addObj,
		fetchTree,
		getObj,
		putObj
	} from '@/api/admin/dept'
  import {
    getPTSelectDic
  } from '@/api/core/coreorganinfo'

	import Treeselect from "@riophae/vue-treeselect"
	import TableForm from './'
	import "@riophae/vue-treeselect/dist/vue-treeselect.css"
  import {mapState} from 'vuex'

	export default {
		name: "DeptForm",
		components: {
			Treeselect,
			TableForm
		},
    props:['deptTypeList'],
		data() {
			return {
				// 遮罩层
				loading: true,
				// 菜单树选项
				deptOptions: [],
				organTypeList: [{
					value: 'P',
					label: '平台'
				}, {
					value: 'F',
					label: '资方'
				}, {
					value: 'M',
					label: '商户'
				}],
				organIdList: [{
					value: '9999',
					label: '测试商户'
				}],
				options: [],
				// 是否显示弹出层
				visible: false,
				form: {
					organType: '',
					organId: undefined,
					organName: undefined,
					name: undefined,
          deptType:undefined,
					sort: 999
				},
				// 表单校验
				rules: {
					name: [{
						required: true,
						message: "部门名称不能为空",
						trigger: "blur"
					}],
					sort: [{
						required: true,
						message: "部门顺序不能为空",
						trigger: "blur"
					}],
          deptType: [{
            required: true,
            message: "部门类型不能为空",
            trigger: "change"
          }],
				}
			};
		},
   /* watch:{
      'form.organType':{
        handler(newVal){
          if(newVal){
            this.getOrgan()
          }

        },
        deep:true
      },
      'form.organId':{
        handler(newVal){
          if(newVal){
            this.selectFunction(newVal)
          }

        },
        deep:true
      }
    },*/
    computed: {
      ...mapState({
        userInfo: (state) => state.user.userInfo,
      }),
    },
		methods: {
      async getOrgan(v){
        this.form.organId='';
        delete this.form.parentId
        this.deptOptions=[];
        this.options= [];
        this.loading = true;
        let res = await  getPTSelectDic({
          type: v || this.form.organType
        })
        this.loading = false;
        this.options= res.data.data;
      },
			init(type, row) {
				this.visible = true;
        this.options= [];
        this.deptOptions=[];
				// this.getTreeselect();
				this.$nextTick(async () => {
          this.$refs['dataForm'].resetFields()
          if (row.id !== null) {
            this.form.parentId = row.id;
          }
					if (type=='2') {//修改
						getObj(row.id).then(async response => {
						  await this.getOrgan(response.data.data.organType)
              await this.selectFunction(response.data.data.organId)
              this.form = response.data.data
						});
					} else if(type=='1') {//子部门新增
            await this.getOrgan(row.organType)
            await this.selectFunction(row.organId)
            this.form.deptId = undefined;
            this.form.organType = row.organType;
            this.form.parentId = row.id;
          } else {//新增 反显当前登录人的机构和机构类型
            await this.getOrgan(this.userInfo.organType)
            await this.selectFunction(this.userInfo.organId)
						this.form.deptId = undefined;
            this.form.organType = this.userInfo.organType;
					}
				})
			},
			// 表单提交
			dataFormSubmit() {
				this.$refs['dataForm'].validate((valid) => {
					if (valid) {
						if (this.form.parentId === undefined) {
							this.form.parentId = 0
						}
						if (this.form.deptId) {
							putObj(this.form).then(data => {
								this.$message.success('修改成功')
								this.visible = false
								this.$emit('refreshDataList')
							});
						} else {
							addObj(this.form).then(data => {
								this.$message.success('添加成功')
								this.visible = false
								this.$emit('refreshDataList')
							})
						}
					}
				})
			},
      selectFunction(a) {
        if(this.options.length!=0){
          let obj = {};
          obj = this.options.find((item)=>{
            return item.organId === a;
          });
          this.form.organName = obj.name;
          this.form.organId = a;
          delete this.form.parentId
          this.deptOptions=[];
          this.getTreeselect();
        }
      },
      getTreeselect() {
        fetchTree(this.form).then(response => {
          console.log(response.data.data)
          	const dept = {
              id:0,
              name: '根部门',
              children: response.data.data
            };
            this.deptOptions.push(dept)
        });
      },
			/** 转换菜单数据结构 */
			normalizer(node) {
				if (node.children && !node.children.length) {
					delete node.children
				}

				return {
					id: node.id,
					label: node.name,
					children: node.children
				}
			},
		}
	};
</script>
