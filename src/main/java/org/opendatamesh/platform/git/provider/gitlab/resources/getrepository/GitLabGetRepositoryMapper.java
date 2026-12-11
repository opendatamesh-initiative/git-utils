package org.opendatamesh.platform.git.provider.gitlab.resources.getrepository;

import org.opendatamesh.platform.git.model.RepositoryOwnerType;
import org.opendatamesh.platform.git.model.Repository;
import org.opendatamesh.platform.git.model.RepositoryVisibility;
import org.opendatamesh.platform.git.provider.gitlab.resources.GitLabRepositoryOwners;

public abstract class GitLabGetRepositoryMapper {

    public static Repository toInternalModel(GitLabGetRepositoryProjectRes projectRes) {
        if (projectRes == null) {
            return null;
        }

        GitLabGetRepositoryNamespaceRes namespace = projectRes.getNamespace();
        String ownerId = GitLabRepositoryOwners.ownerId(
                namespace != null ? namespace.getKind() : null,
                namespace != null ? namespace.getId() : null,
                projectRes.getCreatorId());

        return new Repository(
                String.valueOf(projectRes.getId()),
                projectRes.getName(),
                projectRes.getDescription(),
                projectRes.getHttpUrlToRepo(),
                projectRes.getSshUrlToRepo(),
                projectRes.getDefaultBranch(),
                GitLabRepositoryOwners.ownerType(namespace != null ? namespace.getKind() : null),
                ownerId,
                projectRes.getVisibility().equals("private") ? RepositoryVisibility.PRIVATE
                        : RepositoryVisibility.PUBLIC
        );
    }
}

