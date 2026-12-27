from rest_framework.permissions import BasePermission


class UserOuAdmin(BasePermission):
    message = "Il faut le rôle user ou admin."

    def has_permission(self, request, view):
        roles = getattr(request.user, "roles", set())
        return bool(roles & {"user", "admin"})
