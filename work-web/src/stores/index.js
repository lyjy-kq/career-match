import { defineStore } from 'pinia';

export const useStore = defineStore('main', {
    state: () => ({
        selectedRole: '需求工程师',
        matchResults: [], // 岗位匹配结果
        matchJobInfo: '', // 匹配时的简历内容
    }),
    actions: {
        setSelectedRole(role) {
            this.selectedRole = role;
        },
        setMatchResults(results) {
            this.matchResults = results;
        },
        setMatchJobInfo(info) {
            this.matchJobInfo = info;
        },
        clearMatchData() {
            this.matchResults = [];
            this.matchJobInfo = '';
        },
    },
});
