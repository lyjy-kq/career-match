<template>
  <div class="edit-resume-container">
    <div class="important-tip">注：带<span class="important-star">*</span>的包含重要项，为了能生成准确职业推荐，建议您填写所有重要项</div>
    <div class="edit-header">
      <h1>{{ isEdit ? '编辑简历' : '创建简历' }}</h1>
      <div class="header-actions">
        <el-button @click="goBack">返回</el-button>
        <el-button type="success" @click="triggerUploadOptimizeFile" style="margin-left: 12px;">读取本地简历</el-button>
        <input ref="uploadOptimizeFileInput" type="file" accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document" style="display:none" @change="handleUploadOptimizeFile" />
      </div>
    </div>

    <!-- 上传优化弹窗 -->
    <el-dialog
      v-model="uploadOptimizeDialogVisible"
      title="读取本地简历"
      width="80%"
      :close-on-click-modal="false"
      :destroy-on-close="true"
    >
      <template #default>
        <div class="dialog-body-content">
          <div v-if="uploadOptimizeLoading" class="vanta-bg-container">
            <div ref="vantaRef" class="vanta-bg"></div>
            <div class="vanta-content">
              <div class="loading-text">{{ uploadOptimizeLoadingText }}</div>
            </div>
          </div>
          <div v-else>
            <div v-if="uploadOptimizeError" class="ai-error">
              <el-alert :title="uploadOptimizeError" type="error" show-icon />
            </div>
            <div v-else>
              <!-- 基本信息分块 -->
              <el-card shadow="hover">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.basicInfo" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>基本信息 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadBaseInfoOpen = !uploadBaseInfoOpen" :icon="uploadBaseInfoOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadBaseInfoOpen">
                  <template v-if="uploadBaseInfoShowPreview && !uploadBaseInfoEditMode">
                    <div class="preview-block">
                      <div><b>姓名：</b>{{ uploadBaseInfoForm.name }}</div>
                      <div><b>性别：</b>{{ uploadBaseInfoForm.gender }}</div>
                      <div><b>手机号：</b>{{ uploadBaseInfoForm.phone }}</div>
                      <div><b>邮箱：</b>{{ uploadBaseInfoForm.email }}</div>
                      <div><b>年龄：</b>{{ uploadBaseInfoForm.age }}</div>
                      <div><b>城市：</b>{{ uploadBaseInfoForm.city }}</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadBaseInfoEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadBaseInfoForm" label-width="120px" class="section-form">
                      <el-form-item label="姓名"><el-input v-model="uploadBaseInfoForm.name" /></el-form-item>
                      <el-form-item label="性别"><el-input v-model="uploadBaseInfoForm.gender" /></el-form-item>
                      <el-form-item label="手机号"><el-input v-model="uploadBaseInfoForm.phone" /></el-form-item>
                      <el-form-item label="邮箱"><el-input v-model="uploadBaseInfoForm.email" /></el-form-item>
                      <el-form-item label="年龄"><el-input-number v-model="uploadBaseInfoForm.age" :min="16" :max="100" /></el-form-item>
                      <el-form-item label="城市"><el-input v-model="uploadBaseInfoForm.city" /></el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="uploadBaseInfoEditMode = false; uploadBaseInfoShowPreview = true;">保存</el-button>
                        <el-button @click="uploadBaseInfoEditMode = false; uploadBaseInfoShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 教育信息分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.educationInfo" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>教育信息 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadEduOpen = !uploadEduOpen" :icon="uploadEduOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadEduOpen">
                  <template v-if="uploadEduShowPreview && !uploadEduEditMode">
                    <div class="preview-block">
                      <div><b>最高学历：</b>{{ uploadEduForm.education }}</div>
                      <div><b>学校：</b>{{ uploadEduForm.school }}</div>
                      <div><b>专业：</b>{{ uploadEduForm.major }}</div>
                      <div><b>毕业年份：</b>{{ uploadEduForm.graduationYear }}</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadEduEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadEduForm" :rules="uploadEduRules" ref="uploadEduFormRef" label-width="120px" class="section-form">
                      <el-form-item label="最高学历"><el-input v-model="uploadEduForm.education" /></el-form-item>
                      <el-form-item label="学校"><el-input v-model="uploadEduForm.school" /></el-form-item>
                      <el-form-item label="专业"><el-input v-model="uploadEduForm.major" /></el-form-item>
                      <el-form-item label="毕业年份" prop="graduationYear">
                        <el-input v-model="uploadEduForm.graduationYear" maxlength="4" placeholder="请输入4位数字，如2023" />
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="onUploadEduSave">保存</el-button>
                        <el-button @click="uploadEduEditMode = false; uploadEduShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 证书与荣誉分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.certifications" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>证书与荣誉 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadCertOpen = !uploadCertOpen" :icon="uploadCertOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadCertOpen">
                  <template v-if="uploadCertShowPreview && !uploadCertEditMode">
                    <div class="preview-block">
                      <div v-if="uploadCertForm.certifications">{{ uploadCertForm.certifications }}</div>
                      <div v-else class="empty-tip">暂无内容</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadCertEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadCertForm" label-width="120px" class="section-form">
                      <el-form-item label="证书与荣誉"><el-input type="textarea" v-model="uploadCertForm.certifications" :autosize="{ minRows: 3, maxRows: 8 }" /></el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="uploadCertEditMode = false; uploadCertShowPreview = true;">保存</el-button>
                        <el-button @click="uploadCertEditMode = false; uploadCertShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 语言能力分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.languages" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>语言能力 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadLangOpen = !uploadLangOpen" :icon="uploadLangOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadLangOpen">
                  <template v-if="uploadLangShowPreview && !uploadLangEditMode">
                    <div class="preview-block">
                      <div v-if="uploadLangForm.languages">{{ uploadLangForm.languages }}</div>
                      <div v-else class="empty-tip">暂无内容</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadLangEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadLangForm" label-width="120px" class="section-form">
                      <el-form-item label="语言能力"><el-input type="textarea" v-model="uploadLangForm.languages" :autosize="{ minRows: 2, maxRows: 5 }" /></el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="uploadLangEditMode = false; uploadLangShowPreview = true;">保存</el-button>
                        <el-button @click="uploadLangEditMode = false; uploadLangShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 其他信息分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.otherInfo" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>其他信息</h3>
                    <el-button type="primary" circle size="small" @click="uploadOtherOpen = !uploadOtherOpen" :icon="uploadOtherOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadOtherOpen">
                  <template v-if="uploadOtherShowPreview && !uploadOtherEditMode">
                    <div class="preview-block">
                      <div><b>社交链接：</b>{{ uploadOtherForm.socialLinks || '无' }}</div>
                      <div><b>兴趣爱好：</b>{{ uploadOtherForm.hobbies || '无' }}</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadOtherEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadOtherForm" label-width="120px" class="section-form">
                      <el-form-item label="社交链接"><el-input v-model="uploadOtherForm.socialLinks" /></el-form-item>
                      <el-form-item label="兴趣爱好"><el-input type="textarea" v-model="uploadOtherForm.hobbies" :autosize="{ minRows: 2, maxRows: 5 }" /></el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="uploadOtherEditMode = false; uploadOtherShowPreview = true;">保存</el-button>
                        <el-button @click="uploadOtherEditMode = false; uploadOtherShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 求职意向分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.jobIntention" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>求职意向 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadJobOpen = !uploadJobOpen" :icon="uploadJobOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadJobOpen">
                  <template v-if="uploadJobShowPreview && !uploadJobEditMode">
                    <div class="preview-block">
                      <div><b>求职意向：</b>{{ uploadJobForm.jobIntention }}</div>
                      <div><b>期望薪资：</b>{{ uploadJobForm.expectedSalary || '无' }}</div>
                      <div><b>工作地点：</b>{{ uploadJobForm.preferredLocation || '无' }}</div>
                      <div><b>到岗时间：</b>{{ uploadJobForm.availability || '无' }}</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadJobEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadJobForm" label-width="120px" class="section-form">
                      <el-form-item label="求职意向"><el-input v-model="uploadJobForm.jobIntention" /></el-form-item>
                      <el-row :gutter="20">
                        <el-col :span="12">
                          <el-form-item>
                            <template #label>期望薪资</template>
                            <el-input v-model="uploadJobForm.expectedSalary" placeholder="请输入期望薪资，例如：8k-12k、面议等" />
                          </el-form-item>
                        </el-col>
                        <el-col :span="12">
                          <el-form-item>
                            <template #label>工作地点</template>
                            <el-input v-model="uploadJobForm.preferredLocation" placeholder="请输入期望工作地点，例如：北京、上海等" />
                          </el-form-item>
                        </el-col>
                      </el-row>
                      <el-form-item>
                        <template #label>到岗时间</template>
                        <el-select v-model="uploadJobForm.availability" placeholder="请选择到岗时间" style="width: 100%">
                          <el-option label="随时到岗" value="随时到岗" />
                          <el-option label="一周内到岗" value="一周内到岗" />
                          <el-option label="两周内到岗" value="两周内到岗" />
                          <el-option label="一个月内到岗" value="一个月内到岗" />
                          <el-option label="三个月内到岗" value="三个月内到岗" />
                          <el-option label="面议" value="面议" />
                        </el-select>
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="onUploadJobSave">保存</el-button>
                        <el-button @click="uploadJobEditMode = false; uploadJobShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 工作经验分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.workExperience" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>工作经验 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadWorkOpen = !uploadWorkOpen" :icon="uploadWorkOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadWorkOpen">
                  <template v-if="uploadWorkShowPreview && !uploadWorkEditMode">
                    <div class="preview-block">
                      <div v-if="uploadWorkForm.workExperience">{{ uploadWorkForm.workExperience }}</div>
                      <div v-else class="empty-tip">暂无内容</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadWorkEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadWorkForm" label-width="120px" class="section-form">
                      <el-form-item label="工作经验"><el-input type="textarea" v-model="uploadWorkForm.workExperience" :autosize="{ minRows: 5, maxRows: 15 }" /></el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="onUploadWorkSave">保存</el-button>
                        <el-button @click="uploadWorkEditMode = false; uploadWorkShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 专业技能分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.skills" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>专业技能 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadSkillOpen = !uploadSkillOpen" :icon="uploadSkillOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadSkillOpen">
                  <template v-if="uploadSkillShowPreview && !uploadSkillEditMode">
                    <div class="preview-block">
                      <div v-if="uploadSkillForm.skills">{{ uploadSkillForm.skills }}</div>
                      <div v-else class="empty-tip">暂无内容</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadSkillEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadSkillForm" label-width="120px" class="section-form">
                      <el-form-item>
                        <template #label>专业技能 <span class="important-star">*</span></template>
                        <el-input
                          v-model="uploadSkillForm.skills"
                          type="textarea"
                          :autosize="{ minRows: 3, maxRows: 10 }"
                          placeholder="请填写您的专业技能，如编程语言、工具、证书等"
                        />
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="onUploadSkillSave">保存</el-button>
                        <el-button @click="uploadSkillEditMode = false; uploadSkillShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 项目经验分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.projectExperience" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>项目经验 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadProjectOpen = !uploadProjectOpen" :icon="uploadProjectOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadProjectOpen">
                  <template v-if="uploadProjectShowPreview && !uploadProjectEditMode">
                    <div class="preview-block">
                      <div v-if="uploadProjectForm.projectExperience">{{ uploadProjectForm.projectExperience }}</div>
                      <div v-else class="empty-tip">暂无内容</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadProjectEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadProjectForm" label-width="120px" class="section-form">
                      <el-form-item>
                        <template #label>项目经验 <span class="important-star">*</span></template>
                        <el-input
                          v-model="uploadProjectForm.projectExperience"
                          type="textarea"
                          :autosize="{ minRows: 3, maxRows: 15 }"
                          placeholder="请填写您的项目经验，包括项目名称、时间、职责、技术栈等"
                        />
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="onUploadProjectSave">保存</el-button>
                        <el-button @click="uploadProjectEditMode = false; uploadProjectShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
              <!-- 自我描述分块 -->
              <el-card shadow="hover" class="mt-20">
                <template #header>
                  <div class="card-header">
                    <el-checkbox v-model="uploadOptimizeSelectedSections.selfDescription" style="margin-right: 8px;">应用</el-checkbox>
                    <h3>自我描述 <span class="important-star">*</span></h3>
                    <el-button type="primary" circle size="small" @click="uploadSelfOpen = !uploadSelfOpen" :icon="uploadSelfOpen ? Minus : Plus" />
                  </div>
                </template>
                <template v-if="uploadSelfOpen">
                  <template v-if="uploadSelfShowPreview && !uploadSelfEditMode">
                    <div class="preview-block">
                      <div v-if="uploadSelfForm.selfDescription">{{ uploadSelfForm.selfDescription }}</div>
                      <div v-else class="empty-tip">暂无内容</div>
                    </div>
                    <el-button type="primary" size="small" @click="uploadSelfEditMode = true">继续编辑</el-button>
                  </template>
                  <template v-else>
                    <el-form :model="uploadSelfForm" label-width="120px" class="section-form">
                      <el-form-item>
                        <template #label>自我描述 <span class="important-star">*</span></template>
                        <el-input
                          v-model="uploadSelfForm.selfDescription"
                          type="textarea"
                          :autosize="{ minRows: 3, maxRows: 10 }"
                          placeholder="请简要介绍自己，包括性格、优势、职业规划等"
                        />
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="onUploadSelfSave">保存</el-button>
                        <el-button @click="uploadSelfEditMode = false; uploadSelfShowPreview = true;">取消</el-button>
                      </el-form-item>
                    </el-form>
                  </template>
                </template>
              </el-card>
            </div>
          </div>
        </div>
      </template>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadOptimizeDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="regenerateUploadOptimizeResume" :disabled="uploadOptimizeLoading">重新生成</el-button>
          <el-button type="success" @click="applyUploadOptimizeSections" :disabled="uploadOptimizeLoading || !hasUploadOptimizeSelectedSections">
            {{ hasUploadOptimizeSelectedSections ? '应用选中内容' : '请至少选择一项' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- end 上传优化弹窗 -->

    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <div v-else class="edit-form">
      <el-form
        ref="resumeFormRef"
        :model="resumeForm"
        :rules="rules"
        label-width="120px"
        class="resume-form"
      >
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <h3>基本信息 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleBaseInfo"
                :icon="baseInfoOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="baseInfoOpen">
            <template v-if="baseInfoShowPreview && !baseInfoEditMode">
              <div class="preview-block">
                <div class="avatar-preview">
                  <el-avatar :size="80" :src="resumeForm.avatar || defaultAvatar" />
                  <span class="avatar-label">头像</span>
                </div>
                <div><b>姓名：</b>{{ baseInfoForm.name }}</div>
                <div><b>性别：</b>{{ baseInfoForm.gender }}</div>
                <div><b>手机号：</b>{{ baseInfoForm.phone }}</div>
                <div><b>邮箱：</b>{{ baseInfoForm.email }}</div>
                <div><b>年龄：</b>{{ baseInfoForm.age }}</div>
                <div><b>城市：</b>{{ baseInfoForm.city }}</div>
              </div>
              <el-button type="primary" size="small" @click="onBaseInfoEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="baseInfoForm"
                :rules="baseInfoRules"
                ref="baseInfoFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>头像</template>
                  <div class="avatar-upload-section">
                    <el-avatar :size="100" :src="baseInfoForm.avatar || defaultAvatar" />
                    <div class="avatar-actions">
                      <el-upload
                        class="avatar-uploader"
                        :show-file-list="false"
                        :before-upload="beforeAvatarUpload"
                        :http-request="uploadAvatar"
                        accept="image/*"
                      >
                        <el-button type="primary" size="small">上传头像</el-button>
                      </el-upload>
                      <el-button 
                        v-if="baseInfoForm.avatar" 
                        type="danger" 
                        size="small" 
                        @click="removeAvatar"
                      >
                        删除头像
                      </el-button>
                    </div>
                  </div>
                </el-form-item>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>姓名 <span class="important-star">*</span></template>
                      <el-input v-model="baseInfoForm.name" placeholder="请输入姓名" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>性别 <span class="important-star">*</span></template>
                      <el-select v-model="baseInfoForm.gender" placeholder="请选择性别" style="width: 100%">
                        <el-option label="男" value="男" />
                        <el-option label="女" value="女" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>手机号 <span class="important-star">*</span></template>
                      <el-input v-model="baseInfoForm.phone" placeholder="请输入手机号" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>邮箱 <span class="important-star">*</span></template>
                      <el-input v-model="baseInfoForm.email" placeholder="请输入邮箱" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>城市</template>
                      <el-input v-model="baseInfoForm.city" placeholder="请输入所在城市" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-form-item>
                  <template #label>年龄 <span class="important-star">*</span></template>
                  <el-input-number v-model="baseInfoForm.age" :min="16" :max="100" placeholder="请输入年龄" style="width: 100%" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onBaseInfoSave">保存</el-button>
                  <el-button @click="onBaseInfoCancel">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>教育信息 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleEdu"
                :icon="eduOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="eduOpen">
            <template v-if="eduShowPreview && !eduEditMode">
              <div class="preview-block">
                <div><b>最高学历：</b>{{ eduForm.education }}</div>
                <div><b>学校：</b>{{ eduForm.school }}</div>
                <div><b>专业：</b>{{ eduForm.major }}</div>
                <div><b>毕业年份：</b>{{ eduForm.graduationYear }}</div>
              </div>
              <el-button type="primary" size="small" @click="onEduEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="eduForm"
                :rules="eduRules"
                ref="eduFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>最高学历 <span class="important-star">*</span></template>
                  <el-select v-model="eduForm.education" placeholder="请选择最高学历" style="width: 100%">
                    <el-option label="高中" value="高中" />
                    <el-option label="专科" value="专科" />
                    <el-option label="本科" value="本科" />
                    <el-option label="硕士" value="硕士" />
                    <el-option label="博士" value="博士" />
                    <el-option label="其他" value="其他" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <template #label>学校 <span class="important-star">*</span></template>
                  <el-input v-model="eduForm.school" placeholder="请输入学校名称" />
                </el-form-item>
                <el-form-item>
                  <template #label>专业 <span class="important-star">*</span></template>
                  <el-input v-model="eduForm.major" placeholder="请输入专业名称" />
                </el-form-item>
                <el-form-item>
                  <template #label>毕业年份 <span class="important-star">*</span></template>
                  <el-date-picker
                    v-model="eduForm.graduationYear"
                    type="year"
                    placeholder="请选择毕业年份"
                    style="width: 100%"
                    value-format="YYYY"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onEduSave">保存</el-button>
                  <el-button @click="onEduCancel">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>证书与荣誉 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleCert"
                :icon="certOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="certOpen">
            <template v-if="certShowPreview && !certEditMode">
              <div class="preview-block">
                <div v-if="certForm.certifications">{{ certForm.certifications }}</div>
                <div v-else class="empty-tip">暂无内容</div>
              </div>
              <el-button type="primary" size="small" @click="onCertEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="certForm"
                :rules="certRules"
                ref="certFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>证书与荣誉 <span class="important-star">*</span></template>
                  <el-input
                    v-model="certForm.certifications"
                    type="textarea"
                    :autosize="{ minRows: 3, maxRows: 8 }"
                    placeholder="请列出您获得的证书和荣誉，例如：英语六级证书、优秀毕业生等"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onCertSave">保存</el-button>
                  <el-button @click="onCertCancel">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>语言能力 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleLang"
                :icon="langOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="langOpen">
            <template v-if="langShowPreview && !langEditMode">
              <div class="preview-block">
                <div v-if="langForm.languages">{{ langForm.languages }}</div>
                <div v-else class="empty-tip">暂无内容</div>
              </div>
              <el-button type="primary" size="small" @click="onLangEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="langForm"
                :rules="langRules"
                ref="langFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>语言能力 <span class="important-star">*</span></template>
                  <el-input
                    v-model="langForm.languages"
                    type="textarea"
                    :autosize="{ minRows: 2, maxRows: 5 }"
                    placeholder="请描述您掌握的语言及熟练程度，例如：英语（熟练）、日语（基础）等"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onLangSave">保存</el-button>
                  <el-button @click="onLangCancel">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>其他信息 </h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleOther"
                :icon="otherOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="otherOpen">
            <template v-if="otherShowPreview && !otherEditMode">
              <div class="preview-block">
                <div><b>社交链接：</b>{{ otherForm.socialLinks || '无' }}</div>
                <div><b>兴趣爱好：</b>{{ otherForm.hobbies || '无' }}</div>
              </div>
              <el-button type="primary" size="small" @click="onOtherEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="otherForm"
                :rules="otherRules"
                ref="otherFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>社交链接</template>
                  <el-input v-model="otherForm.socialLinks" placeholder="请输入您的社交媒体链接，例如：GitHub、LinkedIn等" />
                </el-form-item>
                <el-form-item>
                  <template #label>兴趣爱好</template>
                  <el-input
                    v-model="otherForm.hobbies"
                    type="textarea"
                    :autosize="{ minRows: 2, maxRows: 5 }"
                    placeholder="请描述您的兴趣爱好（可选）"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onOtherSave">保存</el-button>
                  <el-button @click="onOtherCancel">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>求职意向 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleJob"
                :icon="jobOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="jobOpen">
            <template v-if="jobShowPreview && !jobEditMode">
              <div class="preview-block">
                <div><b>求职意向：</b>{{ jobForm.jobIntention }}</div>
                <div><b>期望薪资：</b>{{ jobForm.expectedSalary || '无' }}</div>
                <div><b>工作地点：</b>{{ jobForm.preferredLocation || '无' }}</div>
                <div><b>到岗时间：</b>{{ jobForm.availability || '无' }}</div>
              </div>
              <el-button type="primary" size="small" @click="onJobEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="jobForm"
                :rules="jobRules"
                ref="jobFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>求职意向 <span class="important-star">*</span></template>
                  <el-input v-model="jobForm.jobIntention" placeholder="请输入求职意向，例如：前端开发工程师、产品经理等" />
                </el-form-item>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>期望薪资</template>
                      <el-input v-model="jobForm.expectedSalary" placeholder="请输入期望薪资，例如：8k-12k、面议等" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item>
                      <template #label>工作地点</template>
                      <el-input v-model="jobForm.preferredLocation" placeholder="请输入期望工作地点，例如：北京、上海等" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-form-item>
                  <template #label>到岗时间</template>
                  <el-select v-model="jobForm.availability" placeholder="请选择到岗时间" style="width: 100%">
                    <el-option label="随时到岗" value="随时到岗" />
                    <el-option label="一周内到岗" value="一周内到岗" />
                    <el-option label="两周内到岗" value="两周内到岗" />
                    <el-option label="一个月内到岗" value="一个月内到岗" />
                    <el-option label="三个月内到岗" value="三个月内到岗" />
                    <el-option label="面议" value="面议" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onUploadJobSave">保存</el-button>
                  <el-button @click="uploadJobEditMode = false; uploadJobShowPreview = true;">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>工作经验 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleWork"
                :icon="workOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="workOpen">
            <template v-if="workShowPreview && !workEditMode">
              <div class="preview-block">
                <div v-if="workForm.workExperience">{{ workForm.workExperience }}</div>
                <div v-else class="empty-tip">暂无内容</div>
              </div>
              <el-button type="primary" size="small" @click="onWorkEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="workForm"
                :rules="workRules"
                ref="workFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item label="工作经验"><el-input type="textarea" v-model="workForm.workExperience" :autosize="{ minRows: 5, maxRows: 15 }" /></el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onUploadWorkSave">保存</el-button>
                  <el-button @click="uploadWorkEditMode = false; uploadWorkShowPreview = true;">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>专业技能 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleSkill"
                :icon="skillOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="skillOpen">
            <template v-if="skillShowPreview && !skillEditMode">
              <div class="preview-block">
                <div v-if="skillForm.skills">{{ skillForm.skills }}</div>
                <div v-else class="empty-tip">暂无内容</div>
              </div>
              <el-button type="primary" size="small" @click="onSkillEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="skillForm"
                :rules="skillRules"
                ref="skillFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>专业技能 <span class="important-star">*</span></template>
                  <el-input
                    v-model="skillForm.skills"
                    type="textarea"
                    :autosize="{ minRows: 3, maxRows: 10 }"
                    placeholder="请填写您的专业技能，如编程语言、工具、证书等"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onUploadSkillSave">保存</el-button>
                  <el-button @click="uploadSkillEditMode = false; uploadSkillShowPreview = true;">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>项目经验 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleProject"
                :icon="projectOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="projectOpen">
            <template v-if="projectShowPreview && !projectEditMode">
              <div class="preview-block">
                <div v-if="projectForm.projectExperience">{{ projectForm.projectExperience }}</div>
                <div v-else class="empty-tip">暂无内容</div>
              </div>
              <el-button type="primary" size="small" @click="onProjectEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="projectForm"
                :rules="projectRules"
                ref="projectFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>项目经验 <span class="important-star">*</span></template>
                  <el-input
                    v-model="projectForm.projectExperience"
                    type="textarea"
                    :autosize="{ minRows: 3, maxRows: 15 }"
                    placeholder="请填写您的项目经验，包括项目名称、时间、职责、技术栈等"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onUploadProjectSave">保存</el-button>
                  <el-button @click="uploadProjectEditMode = false; uploadProjectShowPreview = true;">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-header">
              <h3>自我描述 <span class="important-star">*</span></h3>
              <el-button
                type="primary"
                circle
                size="small"
                @click="toggleSelf"
                :icon="selfOpen ? Minus : Plus"
              />
            </div>
          </template>
          <template v-if="selfOpen">
            <template v-if="selfShowPreview && !selfEditMode">
              <div class="preview-block">
                <div v-if="selfForm.selfDescription">{{ selfForm.selfDescription }}</div>
                <div v-else class="empty-tip">暂无内容</div>
              </div>
              <el-button type="primary" size="small" @click="onSelfEdit" icon="Edit">继续编辑</el-button>
            </template>
            <template v-else>
              <el-form
                :model="selfForm"
                :rules="selfRules"
                ref="selfFormRef"
                label-width="120px"
                class="section-form"
              >
                <el-form-item>
                  <template #label>自我描述 <span class="important-star">*</span></template>
                  <el-input
                    v-model="selfForm.selfDescription"
                    type="textarea"
                    :autosize="{ minRows: 3, maxRows: 10 }"
                    placeholder="请简要介绍自己，包括性格、优势、职业规划等"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="onUploadSelfSave">保存</el-button>
                  <el-button @click="uploadSelfEditMode = false; uploadSelfShowPreview = true;">取消</el-button>
                </el-form-item>
              </el-form>
            </template>
          </template>
        </el-card>

        <div class="form-actions mt-20">
          <el-button type="primary" @click="submitForm(resumeFormRef)" :loading="submitting">保存简历</el-button>
          <el-button @click="resetForm(resumeFormRef)">重置</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch, nextTick, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getResumeInfo, saveResume, updateResumeAvatar } from '@/api/resume'
import { Plus, Minus } from '@element-plus/icons-vue'
import { uploadOptimizeResumeWithDeepSeek, processResumeWithDeepSeek } from '@/api/deepseek.js'
import * as pdfjsLib from 'pdfjs-dist'
import mammoth from 'mammoth'
import * as THREE from 'three'
import BIRDS from 'vanta/dist/vanta.birds.min'

// 默认头像
import defaultAvatar from '@/assets/default_img.jpg'

const router = useRouter()
const loading = ref(true)
const submitting = ref(false)
const isEdit = ref(false)
const resumeFormRef = ref(null)
const certOpen = ref(false)
const certShowPreview = ref(false)
const certEditMode = ref(false)
const certForm = ref({ certifications: '' })
const certFormRef = ref(null)
const certRules = {
  certifications: [
    { required: true }
  ]
}
const baseInfoOpen = ref(false)
const baseInfoShowPreview = ref(false)
const baseInfoEditMode = ref(false)
const baseInfoForm = ref({ name: '', gender: '', phone: '', email: '', age: null, avatar: '', city: '' })
const baseInfoFormRef = ref(null)
const baseInfoRules = {
  name: [
    { required: true }
  ],
  gender: [{ required: true }],
  phone: [
    { required: true },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码' }
  ],
  email: [
    { required: true },
    { type: 'email', message: '请输入正确的邮箱地址' }
  ],
  age: [{ required: true }]
}
const eduOpen = ref(false)
const eduShowPreview = ref(false)
const eduEditMode = ref(false)
const eduForm = ref({ education: '', school: '', major: '', graduationYear: '' })
const eduFormRef = ref(null)
const eduRules = {
  education: [{ required: true }],
  school: [{ required: true }],
  major: [{ required: true }],
  graduationYear: [{ required: true }]
}
const langOpen = ref(false)
const langShowPreview = ref(false)
const langEditMode = ref(false)
const langForm = ref({ languages: '' })
const langFormRef = ref(null)
const langRules = {
  languages: [
    { required: true }
  ]
}
const otherOpen = ref(false)
const otherShowPreview = ref(false)
const otherEditMode = ref(false)
const otherForm = ref({ socialLinks: '', hobbies: '' })
const otherFormRef = ref(null)
const otherRules = {
  socialLinks: [],
  hobbies: []
}

// 表单数据
const resumeForm = reactive({
  name: '',
  gender: '',
  phone: '',
  email: '',
  age: null,
  city: '',
  education: '',
  school: '',
  major: '',
  workExperience: '',
  skills: '',
  projectExperience: '',
  selfDescription: '',
  jobIntention: '',
  expectedSalary: '',
  certifications: '',
  languages: '',
  preferredLocation: '',
  socialLinks: '',
  hobbies: '',
  graduationYear: '',
  availability: ''
})

// 表单验证规则
const rules = reactive({
  name: [
    { required: true }
  ],
  gender: [{ required: true }],
  phone: [
    { required: true },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码' }
  ],
  email: [
    { required: true },
    { type: 'email', message: '请输入正确的邮箱地址' }
  ],
  education: [{ required: true }],
  school: [{ required: true }],
  major: [{ required: true }],
  jobIntention: [{ required: true }]
})

// 求职意向
const jobOpen = ref(false)
const jobShowPreview = ref(false)
const jobEditMode = ref(false)
const jobForm = ref({ jobIntention: '', expectedSalary: '', preferredLocation: '', availability: '' })
const jobFormRef = ref(null)
const jobRules = {
  jobIntention: [{ required: true }],
  expectedSalary: [],
  preferredLocation: [],
  availability: []
}

// 工作经验
const workOpen = ref(false)
const workShowPreview = ref(false)
const workEditMode = ref(false)
const workForm = ref({ workExperience: '' })
const workFormRef = ref(null)
const workRules = {
  workExperience: [
    { required: true }
  ]
}

// 专业技能
const skillOpen = ref(false)
const skillShowPreview = ref(false)
const skillEditMode = ref(false)
const skillForm = ref({ skills: '' })
const skillFormRef = ref(null)
const skillRules = {
  skills: [
    { required: true }
  ]
}

// 项目经验
const projectOpen = ref(false)
const projectShowPreview = ref(false)
const projectEditMode = ref(false)
const projectForm = ref({ projectExperience: '' })
const projectFormRef = ref(null)
const projectRules = {
  projectExperience: [
    { required: true }
  ]
}

// 自我描述
const selfOpen = ref(false)
const selfShowPreview = ref(false)
const selfEditMode = ref(false)
const selfForm = ref({ selfDescription: '' })
const selfFormRef = ref(null)
const selfRules = {
  selfDescription: [
    { required: true }
  ]
}

// 上传优化弹窗相关变量
const uploadOptimizeDialogVisible = ref(false)
const uploadOptimizeLoading = ref(false)
const uploadOptimizeContent = ref({})
const uploadOptimizeError = ref('')
const uploadOptimizeSelectedSections = ref({
  basicInfo: true,
  educationInfo: true,
  certifications: true,
  languages: true,
  otherInfo: true,
  jobIntention: true,
  workExperience: true,
  skills: true,
  projectExperience: true,
  selfDescription: true
})
const hasUploadOptimizeSelectedSections = computed(() => {
  return Object.keys(uploadOptimizeSelectedSections.value).some(key => 
    uploadOptimizeSelectedSections.value[key] && 
    uploadOptimizeContent.value[key]
  )
})
const uploadOptimizeLoadingText = ref('AI正在为您上传优化简历，请稍候...')
const uploadOptimizeFileInput = ref(null)
const vantaRef = ref(null)
let vantaEffect = null

// 在 setup 顶部添加缓存变量
let lastUploadTextContent = '';

/** 1. 在setup中添加uploadOptimize相关分块变量和表单对象（放在AI优化变量下方） */
const uploadBaseInfoOpen = ref(true)
const uploadBaseInfoShowPreview = ref(true)
const uploadBaseInfoEditMode = ref(false)
const uploadBaseInfoForm = ref({ name: '', gender: '', phone: '', email: '', age: null, avatar: '', city: '' })
const uploadEduOpen = ref(true)
const uploadEduShowPreview = ref(true)
const uploadEduEditMode = ref(false)
const uploadEduForm = ref({ education: '', school: '', major: '', graduationYear: '' })
const uploadCertOpen = ref(true)
const uploadCertShowPreview = ref(true)
const uploadCertEditMode = ref(false)
const uploadCertForm = ref({ certifications: '' })
const uploadLangOpen = ref(true)
const uploadLangShowPreview = ref(true)
const uploadLangEditMode = ref(false)
const uploadLangForm = ref({ languages: '' })
const uploadOtherOpen = ref(true)
const uploadOtherShowPreview = ref(true)
const uploadOtherEditMode = ref(false)
const uploadOtherForm = ref({ socialLinks: '', hobbies: '' })
const uploadJobOpen = ref(true)
const uploadJobShowPreview = ref(true)
const uploadJobEditMode = ref(false)
const uploadJobForm = ref({ jobIntention: '', expectedSalary: '', preferredLocation: '', availability: '' })
const uploadWorkOpen = ref(true)
const uploadWorkShowPreview = ref(true)
const uploadWorkEditMode = ref(false)
const uploadWorkForm = ref({ workExperience: '' })
const uploadSkillOpen = ref(true)
const uploadSkillShowPreview = ref(true)
const uploadSkillEditMode = ref(false)
const uploadSkillForm = ref({ skills: '' })
const uploadProjectOpen = ref(true)
const uploadProjectShowPreview = ref(true)
const uploadProjectEditMode = ref(false)
const uploadProjectForm = ref({ projectExperience: '' })
const uploadSelfOpen = ref(true)
const uploadSelfShowPreview = ref(true)
const uploadSelfEditMode = ref(false)
const uploadSelfForm = ref({ selfDescription: '' })

const uploadEduRules = {
  graduationYear: [
    { required: true, message: '请输入毕业年份', trigger: 'blur' },
    { pattern: /^\\d{4}$/, message: '毕业年份必须为4位数字', trigger: 'blur' }
  ],
  // 其他字段...
}

watch(uploadOptimizeLoading, async (val) => {
  if (val) {
    await nextTick()
    if (!vantaEffect && vantaRef.value) {
      vantaEffect = BIRDS({
        el: vantaRef.value,
        THREE: THREE,
        mouseControls: true,
        touchControls: true,
        gyroControls: false,
        minHeight: 200.00,
        minWidth: 200.00,
        scale: 1.00,
        scaleMobile: 1.00,
        backgroundColor: 0xeceeef,
        quantity: 4.00,
        birdSize: 2.00
      })
    }
  } else {
    if (vantaEffect) {
      vantaEffect.destroy()
      vantaEffect = null
    }
  }
})
onUnmounted(() => {
  if (vantaEffect) {
    vantaEffect.destroy()
    vantaEffect = null
  }
})

onMounted(async () => {
  await fetchResumeData()
  
  // 初始化表单数据
  certForm.value.certifications = resumeForm.certifications
  baseInfoForm.value = {
    name: resumeForm.name,
    gender: resumeForm.gender,
    phone: resumeForm.phone,
    email: resumeForm.email,
    age: resumeForm.age,
    avatar: resumeForm.avatar,
    city: resumeForm.city
  }
  eduForm.value = {
    education: resumeForm.education,
    school: resumeForm.school,
    major: resumeForm.major,
    graduationYear: resumeForm.graduationYear
  }
  langForm.value.languages = resumeForm.languages
  otherForm.value.socialLinks = resumeForm.socialLinks
  otherForm.value.hobbies = resumeForm.hobbies
  jobForm.value = {
    jobIntention: resumeForm.jobIntention,
    expectedSalary: resumeForm.expectedSalary,
    preferredLocation: resumeForm.preferredLocation,
    availability: resumeForm.availability
  }
  workForm.value.workExperience = resumeForm.workExperience
  skillForm.value.skills = resumeForm.skills
  projectForm.value.projectExperience = resumeForm.projectExperience
  selfForm.value.selfDescription = resumeForm.selfDescription
  
  // 根据内容是否填写来决定展开状态和预览状态
  // 基本信息
  if (resumeForm.name || resumeForm.gender || resumeForm.phone || resumeForm.email || resumeForm.age || resumeForm.avatar) {
    baseInfoOpen.value = true
    baseInfoShowPreview.value = true
    baseInfoEditMode.value = false
  } else {
    baseInfoOpen.value = false
    baseInfoShowPreview.value = false
    baseInfoEditMode.value = false
  }
  
  // 证书与荣誉
  if (resumeForm.certifications && resumeForm.certifications.trim() !== '') {
    certOpen.value = true
    certShowPreview.value = true
    certEditMode.value = false
  } else {
    certOpen.value = false
    certShowPreview.value = false
    certEditMode.value = false
  }
  
  // 教育背景
  if (resumeForm.education || resumeForm.school || resumeForm.major || resumeForm.graduationYear) {
    eduOpen.value = true
    eduShowPreview.value = true
    eduEditMode.value = false
  } else {
    eduOpen.value = false
    eduShowPreview.value = false
    eduEditMode.value = false
  }
  
  // 语言能力
  if (resumeForm.languages && resumeForm.languages.trim() !== '') {
    langOpen.value = true
    langShowPreview.value = true
    langEditMode.value = false
  } else {
    langOpen.value = false
    langShowPreview.value = false
    langEditMode.value = false
  }
  
  // 其他信息
  if (resumeForm.socialLinks || resumeForm.hobbies) {
    otherOpen.value = true
    otherShowPreview.value = true
    otherEditMode.value = false
  } else {
    otherOpen.value = false
    otherShowPreview.value = false
    otherEditMode.value = false
  }
  
  // 求职意向
  if (resumeForm.jobIntention || resumeForm.expectedSalary || resumeForm.preferredLocation || resumeForm.availability) {
    jobOpen.value = true
    jobShowPreview.value = true
    jobEditMode.value = false
  } else {
    jobOpen.value = false
    jobShowPreview.value = false
    jobEditMode.value = false
  }
  
  // 工作经验
  if (resumeForm.workExperience && resumeForm.workExperience.trim() !== '') {
    workOpen.value = true
    workShowPreview.value = true
    workEditMode.value = false
  } else {
    workOpen.value = false
    workShowPreview.value = false
    workEditMode.value = false
  }
  
  // 专业技能
  if (resumeForm.skills && resumeForm.skills.trim() !== '') {
    skillOpen.value = true
    skillShowPreview.value = true
    skillEditMode.value = false
  } else {
    skillOpen.value = false
    skillShowPreview.value = false
    skillEditMode.value = false
  }
  
  // 项目经验
  if (resumeForm.projectExperience && resumeForm.projectExperience.trim() !== '') {
    projectOpen.value = true
    projectShowPreview.value = true
    projectEditMode.value = false
  } else {
    projectOpen.value = false
    projectShowPreview.value = false
    projectEditMode.value = false
  }
  
  // 自我描述
  if (resumeForm.selfDescription && resumeForm.selfDescription.trim() !== '') {
    selfOpen.value = true
    selfShowPreview.value = true
    selfEditMode.value = false
  } else {
    selfOpen.value = false
    selfShowPreview.value = false
    selfEditMode.value = false
  }
})

// 获取简历数据
const fetchResumeData = async () => {
  loading.value = true
  try {
    const res = await getResumeInfo()
    console.log("获取简历响应:", res) // 添加日志
    
    if ((res.code === 1 || res.code === 200) && res.data) {
      // 填充表单数据
      Object.keys(resumeForm).forEach(key => {
        if (res.data[key] !== undefined && res.data[key] !== null) {
          resumeForm[key] = res.data[key]
        }
      })
      // 兼容后端不同头像字段名
      resumeForm.avatar = res.data.avatar || res.data.userAvatar || res.data.resume_avatar || ''
      isEdit.value = true
      console.log("设置编辑表单数据:", resumeForm) // 添加日志
    } else {
      console.log("没有获取到简历数据，响应码:", res.code) // 添加日志
      isEdit.value = false
    }
  } catch (error) {
    console.error('获取简历数据失败', error)
    ElMessage.error('获取简历数据失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const submitForm = async (formEl) => {
  if (!formEl) return

  // 新增：同步所有单项内容到 resumeForm
  resumeForm.name = baseInfoForm.value.name
  resumeForm.gender = baseInfoForm.value.gender
  resumeForm.phone = baseInfoForm.value.phone
  resumeForm.email = baseInfoForm.value.email
  resumeForm.age = baseInfoForm.value.age
  resumeForm.avatar = baseInfoForm.value.avatar
  resumeForm.city = baseInfoForm.value.city
  resumeForm.certifications = certForm.value.certifications
  resumeForm.education = eduForm.value.education
  resumeForm.school = eduForm.value.school
  resumeForm.major = eduForm.value.major
  resumeForm.graduationYear = eduForm.value.graduationYear
  resumeForm.languages = langForm.value.languages
  resumeForm.socialLinks = otherForm.value.socialLinks
  resumeForm.hobbies = otherForm.value.hobbies
  resumeForm.jobIntention = jobForm.value.jobIntention
  resumeForm.expectedSalary = jobForm.value.expectedSalary
  resumeForm.preferredLocation = jobForm.value.preferredLocation
  resumeForm.availability = jobForm.value.availability
  resumeForm.workExperience = workForm.value.workExperience
  resumeForm.skills = skillForm.value.skills
  resumeForm.projectExperience = projectForm.value.projectExperience
  resumeForm.selfDescription = selfForm.value.selfDescription

  await formEl.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await saveResume(resumeForm)
        console.log("保存简历响应:", res) // 添加日志
        
        if (res.code === 1 || res.code === 200) { // 修改判断条件
          // 检查重要项
          const importantFields = [
            'name', 'gender', 'phone', 'email',
            'education', 'school', 'major',
            'jobIntention', 'workExperience', 'skills', 'projectExperience', 'selfDescription'
          ];
          const hasMissing = importantFields.some(key => !resumeForm[key] || String(resumeForm[key]).trim() === '');
          if (hasMissing) {
            sessionStorage.setItem('resume_important_missing', '1');
          } else {
            sessionStorage.removeItem('resume_important_missing');
          }
          ElMessage.success(isEdit.value ? '简历更新成功' : '简历创建成功')
          // 添加延时确保数据保存完成
          setTimeout(() => {
            router.push('/resume')
          }, 500)
        } else {
          ElMessage.error(res.msg || '保存失败')
        }
      } catch (error) {
        console.error('保存简历失败', error)
        ElMessage.error('保存简历失败')
      } finally {
        submitting.value = false
      }
    } else {
      ElMessage.warning('请填写必填项')
      return false
    }
  })
}

// 重置表单
const resetForm = async (formEl) => {
  try {
    await ElMessageBox.confirm(
      '确定要重置简历吗？这将清除所有已填写的内容。',
      '确认重置',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    // 重置主表单
    if (formEl) {
      formEl.resetFields()
    }
    
    // 重置resumeForm的所有字段
    Object.keys(resumeForm).forEach(key => {
      if (key === 'age') {
        resumeForm[key] = null
      } else {
        resumeForm[key] = ''
      }
    })
    
    // 重置各个分块表单
    baseInfoForm.value = { name: '', gender: '', phone: '', email: '', age: null, avatar: '', city: '' }
    eduForm.value = { education: '', school: '', major: '', graduationYear: '' }
    certForm.value = { certifications: '' }
    langForm.value = { languages: '' }
    otherForm.value = { socialLinks: '', hobbies: '' }
    jobForm.value = { jobIntention: '', expectedSalary: '', preferredLocation: '', availability: '' }
    workForm.value = { workExperience: '' }
    skillForm.value = { skills: '' }
    projectForm.value = { projectExperience: '' }
    selfForm.value = { selfDescription: '' }
    
    // 重置各个分块的状态
    baseInfoShowPreview.value = false
    baseInfoEditMode.value = false
    eduShowPreview.value = false
    eduEditMode.value = false
    certShowPreview.value = false
    certEditMode.value = false
    langShowPreview.value = false
    langEditMode.value = false
    otherShowPreview.value = false
    otherEditMode.value = false
    jobShowPreview.value = false
    jobEditMode.value = false
    workShowPreview.value = false
    workEditMode.value = false
    skillShowPreview.value = false
    skillEditMode.value = false
    projectShowPreview.value = false
    projectEditMode.value = false
    selfShowPreview.value = false
    selfEditMode.value = false
    
    // 直接保存到数据库，清除数据库中的内容
    try {
      await saveResume(resumeForm)
      ElMessage.success('简历已重置成功')
    } catch (e) {
      ElMessage.error('重置失败，请重试')
    }
  } catch (error) {
    // 用户取消操作，不做任何处理
  }
}

// 返回上一页
const goBack = () => {
  router.push('/resume')
}

function toggleBaseInfo() {
  if (!baseInfoOpen.value) {
    baseInfoOpen.value = true
    if (
      baseInfoForm.value.name ||
      baseInfoForm.value.gender ||
      baseInfoForm.value.phone ||
      baseInfoForm.value.email ||
      baseInfoForm.value.age
    ) {
      baseInfoShowPreview.value = true
      baseInfoEditMode.value = false
    } else {
      baseInfoShowPreview.value = false
      baseInfoEditMode.value = true
    }
  } else {
    baseInfoOpen.value = false
    baseInfoEditMode.value = false
    baseInfoShowPreview.value = false
  }
}

async function onBaseInfoSave() {
  if (
    !baseInfoForm.value.name &&
    !baseInfoForm.value.gender &&
    !baseInfoForm.value.phone &&
    !baseInfoForm.value.email &&
    !baseInfoForm.value.age
  ) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.name = baseInfoForm.value.name
  resumeForm.gender = baseInfoForm.value.gender
  resumeForm.phone = baseInfoForm.value.phone
  resumeForm.email = baseInfoForm.value.email
  resumeForm.age = baseInfoForm.value.age
  resumeForm.avatar = baseInfoForm.value.avatar
  resumeForm.city = baseInfoForm.value.city
  baseInfoShowPreview.value = true
  baseInfoEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onBaseInfoCancel() {
  baseInfoEditMode.value = false
  baseInfoForm.value = {
    name: resumeForm.name,
    gender: resumeForm.gender,
    phone: resumeForm.phone,
    email: resumeForm.email,
    age: resumeForm.age,
    avatar: resumeForm.avatar,
    city: resumeForm.city
  }
  baseInfoShowPreview.value = true
}

function onBaseInfoEdit() {
  // 每次进入编辑模式都同步 baseInfoForm 的所有字段，确保头像等信息回显
  baseInfoForm.value = {
    name: resumeForm.name,
    gender: resumeForm.gender,
    phone: resumeForm.phone,
    email: resumeForm.email,
    age: resumeForm.age,
    avatar: resumeForm.avatar,
    city: resumeForm.city
  }
  baseInfoEditMode.value = true
}

function toggleCert() {
  if (!certOpen.value) {
    certOpen.value = true
    if (certForm.value.certifications && certForm.value.certifications.trim() !== '') {
      certShowPreview.value = true
      certEditMode.value = false
    } else {
      certShowPreview.value = false
      certEditMode.value = true
    }
  } else {
    certOpen.value = false
    certEditMode.value = false
    certShowPreview.value = false
  }
}

async function onCertSave() {
  if (!certForm.value.certifications) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.certifications = certForm.value.certifications
  certShowPreview.value = true
  certEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onCertEdit() {
  certEditMode.value = true
}

function toggleEdu() {
  if (!eduOpen.value) {
    eduOpen.value = true
    if (
      eduForm.value.education ||
      eduForm.value.school ||
      eduForm.value.major ||
      eduForm.value.graduationYear
    ) {
      eduShowPreview.value = true
      eduEditMode.value = false
    } else {
      eduShowPreview.value = false
      eduEditMode.value = true
    }
  } else {
    eduOpen.value = false
    eduEditMode.value = false
    eduShowPreview.value = false
  }
}

async function onEduSave() {
  if (
    !eduForm.value.education &&
    !eduForm.value.school &&
    !eduForm.value.major &&
    !eduForm.value.graduationYear
  ) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.education = eduForm.value.education
  resumeForm.school = eduForm.value.school
  resumeForm.major = eduForm.value.major
  resumeForm.graduationYear = eduForm.value.graduationYear
  eduShowPreview.value = true
  eduEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onEduCancel() {
  eduEditMode.value = false
  eduForm.value = {
    education: resumeForm.education,
    school: resumeForm.school,
    major: resumeForm.major,
    graduationYear: resumeForm.graduationYear
  }
  eduShowPreview.value = true
}

function onEduEdit() {
  eduEditMode.value = true
}

function toggleLang() {
  if (!langOpen.value) {
    langOpen.value = true
    if (langForm.value.languages && langForm.value.languages.trim() !== '') {
      langShowPreview.value = true
      langEditMode.value = false
    } else {
      langShowPreview.value = false
      langEditMode.value = true
    }
  } else {
    langOpen.value = false
    langEditMode.value = false
    langShowPreview.value = false
  }
}

async function onLangSave() {
  if (!langForm.value.languages) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.languages = langForm.value.languages
  langShowPreview.value = true
  langEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onLangCancel() {
  langEditMode.value = false
  langForm.value.languages = resumeForm.languages
  langShowPreview.value = true
}

function onLangEdit() {
  langEditMode.value = true
}

function toggleOther() {
  if (!otherOpen.value) {
    otherOpen.value = true
    if (otherForm.value.socialLinks || otherForm.value.hobbies) {
      otherShowPreview.value = true
      otherEditMode.value = false
    } else {
      otherShowPreview.value = false
      otherEditMode.value = true
    }
  } else {
    otherOpen.value = false
    otherEditMode.value = false
    otherShowPreview.value = false
  }
}

async function onOtherSave() {
  if (!otherForm.value.socialLinks && !otherForm.value.hobbies) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.socialLinks = otherForm.value.socialLinks
  resumeForm.hobbies = otherForm.value.hobbies
  otherShowPreview.value = true
  otherEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onOtherCancel() {
  otherEditMode.value = false
  otherForm.value.socialLinks = resumeForm.socialLinks
  otherForm.value.hobbies = resumeForm.hobbies
  otherShowPreview.value = true
}

function onOtherEdit() {
  otherEditMode.value = true
}

function toggleJob() {
  if (!jobOpen.value) {
    jobOpen.value = true
    if (
      (jobForm.value.jobIntention && jobForm.value.jobIntention.trim() !== '') ||
      (jobForm.value.expectedSalary && jobForm.value.expectedSalary.trim() !== '') ||
      (jobForm.value.preferredLocation && jobForm.value.preferredLocation.trim() !== '') ||
      (jobForm.value.availability && jobForm.value.availability.trim() !== '')
    ) {
      jobShowPreview.value = true
      jobEditMode.value = false
    } else {
      jobShowPreview.value = false
      jobEditMode.value = true
    }
  } else {
    jobOpen.value = false
    jobEditMode.value = false
    jobShowPreview.value = false
  }
}

async function onJobSave() {
  if (
    !jobForm.value.jobIntention &&
    !jobForm.value.expectedSalary &&
    !jobForm.value.preferredLocation &&
    !jobForm.value.availability
  ) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.jobIntention = jobForm.value.jobIntention
  resumeForm.expectedSalary = jobForm.value.expectedSalary
  resumeForm.preferredLocation = jobForm.value.preferredLocation
  resumeForm.availability = jobForm.value.availability
  if (
    (resumeForm.jobIntention && resumeForm.jobIntention.trim() !== '') ||
    (resumeForm.expectedSalary && resumeForm.expectedSalary.trim() !== '') ||
    (resumeForm.preferredLocation && resumeForm.preferredLocation.trim() !== '') ||
    (resumeForm.availability && resumeForm.availability.trim() !== '')
  ) {
    jobShowPreview.value = true
  } else {
    jobShowPreview.value = false
  }
  jobEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onJobCancel() {
  jobEditMode.value = false
  jobForm.value = {
    jobIntention: resumeForm.jobIntention,
    expectedSalary: resumeForm.expectedSalary,
    preferredLocation: resumeForm.preferredLocation,
    availability: resumeForm.availability
  }
  if (
    (resumeForm.jobIntention && resumeForm.jobIntention.trim() !== '') ||
    (resumeForm.expectedSalary && resumeForm.expectedSalary.trim() !== '') ||
    (resumeForm.preferredLocation && resumeForm.preferredLocation.trim() !== '') ||
    (resumeForm.availability && resumeForm.availability.trim() !== '')
  ) {
    jobShowPreview.value = true
  } else {
    jobShowPreview.value = false
  }
}

function onJobEdit() {
  jobEditMode.value = true
}

function toggleWork() {
  if (!workOpen.value) {
    workOpen.value = true
    if (workForm.value.workExperience && workForm.value.workExperience.trim() !== '') {
      workShowPreview.value = true
      workEditMode.value = false
    } else {
      workShowPreview.value = false
      workEditMode.value = true
    }
  } else {
    workOpen.value = false
    workEditMode.value = false
    workShowPreview.value = false
  }
}

async function onWorkSave() {
  if (!workForm.value.workExperience) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.workExperience = workForm.value.workExperience
  if (resumeForm.workExperience && resumeForm.workExperience.trim() !== '') {
    workShowPreview.value = true
  } else {
    workShowPreview.value = false
  }
  workEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onWorkCancel() {
  workEditMode.value = false
  workForm.value.workExperience = resumeForm.workExperience
  if (resumeForm.workExperience && resumeForm.workExperience.trim() !== '') {
    workShowPreview.value = true
  } else {
    workShowPreview.value = false
  }
}

function onWorkEdit() {
  workEditMode.value = true
}

function toggleSkill() {
  if (!skillOpen.value) {
    skillOpen.value = true
    if (skillForm.value.skills && skillForm.value.skills.trim() !== '') {
      skillShowPreview.value = true
      skillEditMode.value = false
    } else {
      skillShowPreview.value = false
      skillEditMode.value = true
    }
  } else {
    skillOpen.value = false
    skillEditMode.value = false
    skillShowPreview.value = false
  }
}

async function onSkillSave() {
  if (!skillForm.value.skills) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.skills = skillForm.value.skills
  if (resumeForm.skills && resumeForm.skills.trim() !== '') {
    skillShowPreview.value = true
  } else {
    skillShowPreview.value = false
  }
  skillEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onSkillCancel() {
  skillEditMode.value = false
  skillForm.value.skills = resumeForm.skills
  if (resumeForm.skills && resumeForm.skills.trim() !== '') {
    skillShowPreview.value = true
  } else {
    skillShowPreview.value = false
  }
}

function onSkillEdit() {
  skillEditMode.value = true
}

function toggleProject() {
  if (!projectOpen.value) {
    projectOpen.value = true
    if (projectForm.value.projectExperience && projectForm.value.projectExperience.trim() !== '') {
      projectShowPreview.value = true
      projectEditMode.value = false
    } else {
      projectShowPreview.value = false
      projectEditMode.value = true
    }
  } else {
    projectOpen.value = false
    projectEditMode.value = false
    projectShowPreview.value = false
  }
}

async function onProjectSave() {
  if (!projectForm.value.projectExperience) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.projectExperience = projectForm.value.projectExperience
  if (resumeForm.projectExperience && resumeForm.projectExperience.trim() !== '') {
    projectShowPreview.value = true
  } else {
    projectShowPreview.value = false
  }
  projectEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onProjectCancel() {
  projectEditMode.value = false
  projectForm.value.projectExperience = resumeForm.projectExperience
  if (resumeForm.projectExperience && resumeForm.projectExperience.trim() !== '') {
    projectShowPreview.value = true
  } else {
    projectShowPreview.value = false
  }
}

function onProjectEdit() {
  projectEditMode.value = true
}

function toggleSelf() {
  if (!selfOpen.value) {
    selfOpen.value = true
    if (selfForm.value.selfDescription && selfForm.value.selfDescription.trim() !== '') {
      selfShowPreview.value = true
      selfEditMode.value = false
    } else {
      selfShowPreview.value = false
      selfEditMode.value = true
    }
  } else {
    selfOpen.value = false
    selfEditMode.value = false
    selfShowPreview.value = false
  }
}

async function onSelfSave() {
  if (!selfForm.value.selfDescription) {
    ElMessage.warning('请填写内容')
    return
  }
  resumeForm.selfDescription = selfForm.value.selfDescription
  if (resumeForm.selfDescription && resumeForm.selfDescription.trim() !== '') {
    selfShowPreview.value = true
  } else {
    selfShowPreview.value = false
  }
  selfEditMode.value = false
  try {
    await saveResume(resumeForm)
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error('保存到数据库失败')
  }
}

function onSelfCancel() {
  selfEditMode.value = false
  selfForm.value.selfDescription = resumeForm.selfDescription
  if (resumeForm.selfDescription && resumeForm.selfDescription.trim() !== '') {
    selfShowPreview.value = true
  } else {
    selfShowPreview.value = false
  }
}

function onSelfEdit() {
  selfEditMode.value = true
}

// 上传优化按钮逻辑
function triggerUploadOptimizeFile() {
  if (uploadOptimizeFileInput.value) uploadOptimizeFileInput.value.value = '';
  uploadOptimizeFileInput.value.click();
}

// 修改 handleUploadOptimizeFile，缓存原始文本
async function handleUploadOptimizeFile(event) {
  const file = event.target.files[0];
  console.log('[简历上传] 选择文件:', file);
  if (!file) return;
  uploadOptimizeDialogVisible.value = true;
  uploadOptimizeLoading.value = true;
  uploadOptimizeContent.value = {};
  uploadOptimizeError.value = '';
  uploadOptimizeLoadingText.value = '正在分析您上传的简历';
  try {
    const textContent = await extractTextFromFile(file);
    lastUploadTextContent = textContent; // 缓存原始文本
    console.log('[简历上传] 提取文本成功:', textContent.slice(0, 200));
    const analyzedContent = await processResumeWithDeepSeek(textContent);
    console.log('[简历上传] deepseek分析结果:', analyzedContent);
    uploadOptimizeLoadingText.value = '分析完成，正在优化您的简历';
    const result = await uploadOptimizeResumeWithDeepSeek({ ...resumeForm, analyzedText: analyzedContent });
    console.log('[简历上传] 优化API返回:', result);
    if (result.error) {
      uploadOptimizeError.value = result.error;
      uploadOptimizeContent.value = result;
    } else {
      uploadOptimizeContent.value = result;
      uploadOptimizeError.value = '';
      // 填充分块表单对象
      uploadBaseInfoForm.value = {
        name: result.name || '',
        gender: result.gender || '',
        phone: result.phone || '',
        email: result.email || '',
        age: result.age || null,
        avatar: result.avatar || '',
        city: result.city || ''
      }
      uploadEduForm.value = {
        education: result.education || '',
        school: result.school || '',
        major: result.major || '',
        graduationYear: result.graduationYear || ''
      }
      uploadCertForm.value = { certifications: result.certifications || '' }
      uploadLangForm.value = { languages: result.languages || '' }
      uploadOtherForm.value = { socialLinks: result.socialLinks || '', hobbies: result.hobbies || '' }
      uploadJobForm.value = {
        jobIntention: result.jobIntention || '',
        expectedSalary: result.expectedSalary || '',
        preferredLocation: result.preferredLocation || '',
        availability: result.availability || ''
      }
      uploadWorkForm.value = { workExperience: result.workExperience || '' }
      uploadSkillForm.value = { skills: result.skills || '' }
      uploadProjectForm.value = { projectExperience: result.projectExperience || '' }
      uploadSelfForm.value = { selfDescription: result.selfDescription || '' }
    }
  } catch (e) {
    console.error('[简历上传] 处理异常:', e);
    uploadOptimizeError.value = e.message || '上传优化失败';
  } finally {
    uploadOptimizeLoading.value = false;
  }
}

async function extractTextFromFile(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = async (e) => {
      try {
        let text = '';
        if (file.type === 'application/pdf') {
          console.log('[简历上传] 识别为PDF，开始提取...');
          text = await extractTextFromPDF(e.target.result);
        } else {
          console.log('[简历上传] 识别为Word，开始提取...');
          text = await extractTextFromWord(e.target.result);
        }
        resolve(text);
      } catch (error) {
        console.error('[简历上传] 文本提取失败:', error);
        reject(error);
      }
    };
    reader.onerror = (err) => {
      console.error('[简历上传] 文件读取失败:', err);
      reject(new Error('文件读取失败'));
    };
    reader.readAsArrayBuffer(file);
  });
}

async function extractTextFromPDF(arrayBuffer) {
  if (!pdfjsLib.GlobalWorkerOptions.workerSrc) {
    pdfjsLib.GlobalWorkerOptions.workerSrc = '/pdf.worker.min.js';
  }
  const loadingTask = pdfjsLib.getDocument({ data: arrayBuffer });
  const pdf = await loadingTask.promise;
  let fullText = '';
  for (let pageNum = 1; pageNum <= pdf.numPages; pageNum++) {
    const page = await pdf.getPage(pageNum);
    const textContent = await page.getTextContent();
    const pageText = textContent.items.map(item => item.str).join(' ');
    fullText += pageText + '\n';
    console.log(`[简历上传] PDF第${pageNum}页提取内容:`, pageText.slice(0, 100));
  }
  return fullText.trim();
}

async function extractTextFromWord(arrayBuffer) {
  const result = await mammoth.extractRawText({ arrayBuffer });
  console.log('[简历上传] Word提取内容:', result.value.slice(0, 200));
  return result.value;
}

// 头像上传相关方法
const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('上传头像图片只能是 JPG/PNG/GIF 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传头像图片大小不能超过 2MB!')
    return false
  }
  return true
}

const uploadAvatar = async (options) => {
  const file = options.file
  const reader = new FileReader()
  reader.onload = async (e) => {
    try {
      const avatarData = e.target.result
      const response = await updateResumeAvatar(avatarData)
      
      if (response.code === 200) {
        baseInfoForm.value.avatar = avatarData
        resumeForm.avatar = avatarData
        ElMessage.success('头像上传成功')
      } else {
        ElMessage.error(response.message || '头像上传失败')
      }
    } catch (error) {
      console.error('头像上传失败:', error)
      ElMessage.error('头像上传失败，请稍后重试')
    }
  }
  reader.readAsDataURL(file)
}

const removeAvatar = async () => {
  try {
    const response = await updateResumeAvatar('')
    
    if (response.code === 200) {
      baseInfoForm.value.avatar = ''
      resumeForm.avatar = ''
      ElMessage.success('头像已删除')
    } else {
      ElMessage.error(response.message || '头像删除失败')
    }
  } catch (error) {
    console.error('头像删除失败:', error)
    ElMessage.error('头像删除失败，请稍后重试')
  }
}

// 修复 regenerateUploadOptimizeResume，重新分析上一次原始文本
function regenerateUploadOptimizeResume() {
  if (!lastUploadTextContent) {
    ElMessage.warning('请先上传简历文件');
    return;
  }
  uploadOptimizeLoading.value = true;
  uploadOptimizeError.value = '';
  uploadOptimizeLoadingText.value = '正在重新分析您的简历';
  console.log('[简历上传] 重新分析上次文本:', lastUploadTextContent.slice(0, 200));
  processResumeWithDeepSeek(lastUploadTextContent)
    .then(analyzedContent => {
      console.log('[简历上传] 重新分析deepseek结果:', analyzedContent);
      uploadOptimizeLoadingText.value = '分析完成，正在优化您的简历';
      return uploadOptimizeResumeWithDeepSeek({ ...resumeForm, analyzedText: analyzedContent });
    })
    .then(result => {
      console.log('[简历上传] 重新优化API返回:', result);
      if (result.error) {
        uploadOptimizeError.value = result.error;
        uploadOptimizeContent.value = result;
      } else {
        uploadOptimizeContent.value = result;
        uploadOptimizeError.value = '';
      }
    })
    .catch(e => {
      console.error('[简历上传] 重新优化异常:', e);
      uploadOptimizeError.value = e.message || '重新优化失败';
    })
    .finally(() => {
      uploadOptimizeLoading.value = false;
    });
}

async function applyUploadOptimizeSections() {
  if (!hasUploadOptimizeSelectedSections.value) {
    ElMessage.warning('请至少选择一个部分应用')
    return
  }
  if (uploadOptimizeError.value) {
    ElMessage.warning('有错误发生，无法应用内容')
    return
  }
  try {
    // 组装最新内容，仅合并选中的分块
    const updatedResume = { ...resumeForm }
    const selected = uploadOptimizeSelectedSections.value
    if (selected.basicInfo) {
      updatedResume.name = uploadBaseInfoForm.value.name
      updatedResume.gender = uploadBaseInfoForm.value.gender
      updatedResume.phone = uploadBaseInfoForm.value.phone
      updatedResume.email = uploadBaseInfoForm.value.email
      updatedResume.age = uploadBaseInfoForm.value.age
      updatedResume.city = uploadBaseInfoForm.value.city
    }
    if (selected.educationInfo) {
      updatedResume.education = uploadEduForm.value.education
      updatedResume.school = uploadEduForm.value.school
      updatedResume.major = uploadEduForm.value.major
      updatedResume.graduationYear = uploadEduForm.value.graduationYear
    }
    if (selected.certifications) {
      updatedResume.certifications = uploadCertForm.value.certifications
    }
    if (selected.languages) {
      updatedResume.languages = uploadLangForm.value.languages
    }
    if (selected.otherInfo) {
      updatedResume.socialLinks = uploadOtherForm.value.socialLinks
      updatedResume.hobbies = uploadOtherForm.value.hobbies
    }
    if (selected.jobIntention) {
      updatedResume.jobIntention = uploadJobForm.value.jobIntention
      updatedResume.expectedSalary = uploadJobForm.value.expectedSalary
      updatedResume.preferredLocation = uploadJobForm.value.preferredLocation
      updatedResume.availability = uploadJobForm.value.availability
    }
    if (selected.workExperience) {
      updatedResume.workExperience = uploadWorkForm.value.workExperience
    }
    if (selected.skills) {
      updatedResume.skills = uploadSkillForm.value.skills
    }
    if (selected.projectExperience) {
      updatedResume.projectExperience = uploadProjectForm.value.projectExperience
    }
    if (selected.selfDescription) {
      updatedResume.selfDescription = uploadSelfForm.value.selfDescription
    }
    // 更新主表单
    Object.keys(updatedResume).forEach(key => {
      resumeForm[key] = updatedResume[key]
    })
    // 自动保存
    const res = await saveResume(updatedResume)
    if (res.code === 1 || res.code === 200) {
      ElMessage.success('内容已应用并保存到简历！')
      uploadOptimizeDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) {
    ElMessage.error('应用内容失败: ' + (e.message || e))
  }
}
</script>

<style scoped>
.edit-resume-container {
  max-width: 900px;
  margin: 20px auto;
  padding: 20px;
}

.edit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.loading-container {
  padding: 20px;
}

.mt-20 {
  margin-top: 20px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.preview-block {
  padding: 10px 20px;
  color: #222;
  background: #f8f9fa;
  border-radius: 6px;
  margin-bottom: 10px;
}
.empty-tip {
  color: #aaa;
  font-style: italic;
}

.important-star { color: #f56c6c; margin-left: 2px; }
.important-tip { color: #f56c6c; font-size: 14px; margin-bottom: 12px; }

/* AI简历样式（上传优化和AI优化弹窗通用） */
.ai-resume-loading {
  text-align: center;
  padding: 20px;
}

.loading-text {
  margin-top: 20px;
  font-size: 16px;
  color: #909399;
}

.ai-options {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.ai-error {
  margin-bottom: 20px;
}

.raw-content {
  margin-top: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
  padding: 15px;
  max-height: 300px;
  overflow-y: auto;
}

.ai-resume-sections {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.ai-section-card {
  width: calc(50% - 10px);
  margin-bottom: 15px;
  transition: all 0.3s;
}

@media (max-width: 768px) {
  .ai-section-card {
    width: 100%;
  }
}

.ai-section-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.ai-section-card pre {
  white-space: pre-wrap;
  font-family: 'Arial', sans-serif;
  margin: 0;
  line-height: 1.6;
  font-size: 14px;
  padding: 10px;
  color: #606266;
  max-height: 200px;
  overflow-y: auto;
}

/* 头像上传样式 */
.avatar-upload-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.avatar-uploader {
  display: inline-block;
}

.avatar-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.avatar-label {
  font-size: 14px;
  color: #606266;
}

.section-content {
  line-height: 1.6;
  color: #333;
  padding: 10px;
}

.section-content div {
  margin-bottom: 8px;
}

.section-content div:last-child {
  margin-bottom: 0;
}

.section-content b {
  color: #409eff;
  font-weight: 600;
}

.el-dialog__body {
  position: relative !important;
  min-height: 500px;
  padding: 0 !important;
}
.dialog-body-content {
  position: relative;
  width: 100%;
  min-height: 500px;
}
.vanta-bg-container {
  position: absolute;
  inset: 0;
  width: 100%; height: 100%;
  z-index: 10;
  overflow: hidden;
}
.vanta-bg {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  width: 100%; height: 100%;
  z-index: 1;
}
.vanta-content {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}
.vanta-content .loading-text {
  font-size: 22px;
  color: #888;
  margin-bottom: 20px;
  pointer-events: auto;
}
</style> 


