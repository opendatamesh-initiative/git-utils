package org.opendatamesh.platform.git.provider.gitlab.resources;

import org.opendatamesh.platform.git.model.RepositoryOwnerType;

/**
 * Owner of a GitLab project, read from its namespace.
 */
public abstract class GitLabRepositoryOwners {

    private static final String GROUP_NAMESPACE_KIND = "group";

    /**
     * The owner id of a GitLab project: the group id for a project in a group (the same id listed by
     * {@code listOrganizations} and used as {@code namespace_id} when creating a project), otherwise the
     * user who created it, or the namespace id when the creator is unknown.
     */
    public static String ownerId(String namespaceKind, Long namespaceId, Long creatorId) {
        if (isGroup(namespaceKind) && namespaceId != null) {
            return String.valueOf(namespaceId);
        }
        if (creatorId != null) {
            return String.valueOf(creatorId);
        }
        return namespaceId != null ? String.valueOf(namespaceId) : null;
    }

    public static RepositoryOwnerType ownerType(String namespaceKind) {
        return isGroup(namespaceKind) ? RepositoryOwnerType.ORGANIZATION : RepositoryOwnerType.ACCOUNT;
    }

    private static boolean isGroup(String namespaceKind) {
        return GROUP_NAMESPACE_KIND.equalsIgnoreCase(namespaceKind);
    }
}
