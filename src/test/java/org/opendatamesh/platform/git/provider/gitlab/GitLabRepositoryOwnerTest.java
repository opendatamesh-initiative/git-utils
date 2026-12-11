package org.opendatamesh.platform.git.provider.gitlab;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.opendatamesh.platform.git.model.Repository;
import org.opendatamesh.platform.git.model.RepositoryOwnerType;
import org.opendatamesh.platform.git.provider.gitlab.resources.createrepository.GitLabCreateRepositoryMapper;
import org.opendatamesh.platform.git.provider.gitlab.resources.createrepository.GitLabCreateRepositoryProjectRes;
import org.opendatamesh.platform.git.provider.gitlab.resources.getrepository.GitLabGetRepositoryMapper;
import org.opendatamesh.platform.git.provider.gitlab.resources.getrepository.GitLabGetRepositoryProjectRes;
import org.opendatamesh.platform.git.provider.gitlab.resources.listrepositories.GitLabListRepositoriesMapper;
import org.opendatamesh.platform.git.provider.gitlab.resources.listrepositories.GitLabListRepositoriesProjectRes;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The owner of a GitLab project in a group is the group (the id listed by listOrganizations), not the
 * user who created the project.
 */
class GitLabRepositoryOwnerTest {

    private static final long CREATOR_ID = 30347362L;
    private static final long GROUP_ID = 148702653L;
    private static final long SUBGROUP_ID = 148506317L;
    private static final long USER_NAMESPACE_ID = 58712947L;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Test
    void whenListedProjectIsInAGroupThenOwnerIdIsTheGroupId() throws Exception {
        Repository repository = GitLabListRepositoriesMapper.toInternalModel(
                project(GitLabListRepositoriesProjectRes.class, groupNamespace(GROUP_ID, "a2apoc")),
                RepositoryOwnerType.ORGANIZATION);

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(GROUP_ID));
        assertThat(repository.getOwnerType()).isEqualTo(RepositoryOwnerType.ORGANIZATION);
    }

    @Test
    void whenListedProjectIsInASubgroupThenOwnerIdIsTheSubgroupId() throws Exception {
        Repository repository = GitLabListRepositoriesMapper.toInternalModel(
                project(GitLabListRepositoriesProjectRes.class, groupNamespace(SUBGROUP_ID, "blindata/loro-piana")),
                RepositoryOwnerType.ORGANIZATION);

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(SUBGROUP_ID));
    }

    @Test
    void whenListedProjectIsInAUserNamespaceThenOwnerIdIsTheCreator() throws Exception {
        Repository repository = GitLabListRepositoriesMapper.toInternalModel(
                project(GitLabListRepositoriesProjectRes.class, userNamespace()),
                RepositoryOwnerType.ACCOUNT);

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(CREATOR_ID));
        assertThat(repository.getOwnerType()).isEqualTo(RepositoryOwnerType.ACCOUNT);
    }

    @Test
    void whenFetchedProjectIsInAGroupThenOwnerIsTheGroup() throws Exception {
        Repository repository = GitLabGetRepositoryMapper.toInternalModel(
                project(GitLabGetRepositoryProjectRes.class, groupNamespace(GROUP_ID, "a2apoc")));

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(GROUP_ID));
        assertThat(repository.getOwnerType()).isEqualTo(RepositoryOwnerType.ORGANIZATION);
    }

    @Test
    void whenFetchedProjectIsInAUserNamespaceThenOwnerIsTheCreatorAccount() throws Exception {
        Repository repository = GitLabGetRepositoryMapper.toInternalModel(
                project(GitLabGetRepositoryProjectRes.class, userNamespace()));

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(CREATOR_ID));
        assertThat(repository.getOwnerType()).isEqualTo(RepositoryOwnerType.ACCOUNT);
    }

    @Test
    void whenProjectIsCreatedInAGroupThenOwnerIdIsTheGroupId() throws Exception {
        Repository repository = GitLabCreateRepositoryMapper.toInternalModel(
                project(GitLabCreateRepositoryProjectRes.class, groupNamespace(GROUP_ID, "a2apoc")),
                RepositoryOwnerType.ORGANIZATION);

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(GROUP_ID));
    }

    @Test
    void whenProjectHasNoCreatorThenOwnerIdIsTheNamespaceId() throws Exception {
        String json = "{\"id\": 1, \"name\": \"repo\", \"visibility\": \"private\", \"namespace\": "
                + userNamespace() + "}";
        Repository repository = GitLabListRepositoriesMapper.toInternalModel(
                objectMapper.readValue(json, GitLabListRepositoriesProjectRes.class), RepositoryOwnerType.ACCOUNT);

        assertThat(repository.getOwnerId()).isEqualTo(String.valueOf(USER_NAMESPACE_ID));
    }

    private <T> T project(Class<T> type, String namespaceJson) throws Exception {
        String json = "{"
                + "\"id\": 89764207,"
                + "\"name\": \"dataContractGovernance\","
                + "\"visibility\": \"private\","
                + "\"creator_id\": " + CREATOR_ID + ","
                + "\"namespace\": " + namespaceJson
                + "}";
        return objectMapper.readValue(json, type);
    }

    private static String groupNamespace(long id, String fullPath) {
        return "{\"id\": " + id + ", \"kind\": \"group\", \"full_path\": \"" + fullPath + "\"}";
    }

    private static String userNamespace() {
        return "{\"id\": " + USER_NAMESPACE_ID + ", \"kind\": \"user\", \"full_path\": \"test-user\"}";
    }
}
