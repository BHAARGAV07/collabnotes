import api from './api';

export const listWorkspaces = () => api.get('/workspaces');
export const getWorkspace = (workspaceId) => api.get(`/workspaces/${workspaceId}`);
export const createWorkspace = (payload) => api.post('/workspaces', payload);
export const updateWorkspace = (workspaceId, payload) => api.patch(`/workspaces/${workspaceId}`, payload);
export const deleteWorkspace = (workspaceId) => api.delete(`/workspaces/${workspaceId}`);
export const listMembers = (workspaceId) => api.get(`/workspaces/${workspaceId}/members`);
export const addMember = (workspaceId, payload) => api.post(`/workspaces/${workspaceId}/members`, payload);
export const updateMemberRole = (workspaceId, memberId, payload) => api.patch(`/workspaces/${workspaceId}/members/${memberId}`, payload);
export const removeMember = (workspaceId, memberId) => api.delete(`/workspaces/${workspaceId}/members/${memberId}`);
export const leaveWorkspace = (workspaceId) => api.delete(`/workspaces/${workspaceId}/members/me`);
