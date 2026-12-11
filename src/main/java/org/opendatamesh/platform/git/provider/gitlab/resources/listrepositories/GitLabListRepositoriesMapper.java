package org.opendatamesh.platform.git.provider.gitlab.resources.listrepositories;

import org.opendatamesh.platform.git.model.RepositoryOwnerType;
import org.opendatamesh.platform.git.model.Repository;
import org.opendatamesh.platform.git.model.RepositoryVisibility;
import org.opendatamesh.platform.git.provider.gitlab.resources.GitLabRepositoryOwners;

public abstract class GitLabListRepositoriesMapper {

    public static Repository toInternalModel(GitLabListRepositoriesProjectRes projectRes,
            RepositoryOwnerType ownerType) {
        if (projectRes == null) {
            return null;
        }

        GitLabListRepositoriesNamespaceRes namespace = projectRes.getNamespace();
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
                ownerType,
                ownerId,
                projectRes.getVisibility().equals("private") ? RepositoryVisibility.PRIVATE
                        : RepositoryVisibility.PUBLIC
        );
    }
}

