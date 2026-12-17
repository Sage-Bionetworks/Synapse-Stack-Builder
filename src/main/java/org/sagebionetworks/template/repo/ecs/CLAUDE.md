# CLAUDE.md — `repo/ecs`

ECS Fargate deployment target for repository environments, an alternative to Elastic Beanstalk (selected per environment type, see `repo/CLAUDE.md`). Unlike the rest of the codebase, this package does NOT go through the Velocity → CloudFormation pipeline for the image: `DockerImageBuilderImpl` builds a Docker image locally and pushes it to ECR, or resolves one that was pushed before the deployment, and `ecs-fargate-template.json.vpt` references the resulting image URI.

## Flow

`buildAndPushImage()`: download WAR from Artifactory → render a build context (Dockerfile, server.xml, startup.sh, nginx.conf from `.vpt` templates + a self-signed TLS cert) → `docker buildx build` → `aws ecr` login → `docker push`. Returns the image URI consumed by the Fargate template.

`getPrebuiltImageUri()`: when `org.sagebionetworks.ecs.image.tag.portal` is set (`PROPERTY_KEY_ECS_IMAGE_TAG_PORTAL`), `RepositoryTemplateBuilderImpl.createEcsEnvironments()` describes the portal with a prebuilt image instead of a WAR. Only the portal reads an image tag (`getPrebuiltImageTag`): the prebuilt-image branch of the template is the contract of the portal's image, the Node server of the React web client (synapse-web-client in synapse-web-monorepo). `RepositoryTemplateBuilderImpl.buildAndDeploy()` calls it through `resolvePrebuiltImages()` before it deploys any repository stack. It checks the tag against Docker's tag grammar (the tag reaches `sh -c`) and runs `aws ecr describe-images`, so a missing image fails before `buildAndDeploy()` deploys any repository stack.

## Prebuilt images

`EcsEnvironmentDescriptor.isPrebuiltImage()` switches the Fargate template to the prebuilt-image contract; with it false, the template renders exactly as it does for a WAR-built image (`RepositoryTemplateBuilderImplTest`'s golden digests pin that render).

- **Plain HTTP to the container**: the target group protocol is `getContainerProtocol()`. The ALB still terminates TLS on 443.
- **Sizing and health check per type**: `org.sagebionetworks.ecs.task.cpu|task.memory|container.port.portal` and `org.sagebionetworks.ecs.health.check.url.portal` (`*_PER_TYPE` constants), falling back to the global ECS keys and `beanstalk.health.check.url.portal`. A WAR-built image always uses the global keys, because `DockerImageBuilderImpl` bakes the global port and JVM heap into it.
- **Environment**: `SYNAPSE_STACK`, `SYNAPSE_STACK_INSTANCE`, `PORT` and `TRUSTED_PROXY_COUNT`, besides the `org.sagebionetworks.*` variables every environment gets. The template writes `TRUSTED_PROXY_COUNT` as `1` and says why there: the ALB is the one proxy that appends to `X-Forwarded-For`, because the NLB in front passes TCP through.
- **Logs go to stdout**: no Tomcat log sidecars or volume, no multiline pattern, default ephemeral storage.
- **No container health check**: the Node image has no curl; the target group health check and the deployment circuit breaker cover it. The service's health-check grace period is 120 s instead of the 600 s a Tomcat start needs.
- The shared stack opens the container port from the load balancer security group (`prebuiltImageContainerPorts`).
- **Task role**: the portal's ECS task role (`SynapesPortalEcsTaskRole` in the shared template) holds only AppConfig reads and what ECS Exec needs: the `ssmmessages` channels, plus `logs:DescribeLogGroups` and writes to the portal's own log groups (`/ecs/portal-<stack>-<instance>-*`), because ECS Exec logs each session to the container's awslogs group with the task role. It does not share the Beanstalk portal's managed policy, and it is not exempt from the CMK key policy's Deny.

## Constraints

- **Docker build MUST stay `docker buildx build --platform linux/arm64`** — the Fargate task definition declares `runtimePlatform` ARM64 regardless of the build host's architecture (`DockerImageBuilderImpl.dockerBuild`). Changing the platform produces an image the task cannot run.
- **Docker / `aws sts` / `aws ecr` are invoked by shelling out** via `ProcessBuilder` (`sh -c` for piped commands), not the Java AWS SDK. This is deliberate — since Docker itself must be shelled out to, switching just ECR auth to a Java client adds complexity without removing the CLI dependency (comment in `ecrLogin`). The AWS CLI and Docker with buildx must be present on the build host.
- **Region is hardcoded `us-east-1`.** Image URI format is `{account}.dkr.ecr.{region}.amazonaws.com/{ecrRepoName}:{tag}`; tag is `{stack}-{instance}-{version}-{number}`; ECR repo name is `{stack}-synapse-{shortName}` (`getEcrRepositoryName`). The ECR repositories themselves are created by `global/ecr-repositories.json.vpt`.
- **The portal ECR repository is `IMMUTABLE`**, so a deployed portal tag always names the image it was deployed with. Repo and workers stay mutable: re-running Stack-Builder for the same instance, version and number re-pushes the same `{stack}-{instance}-{version}-{number}` tag. For the same reason, a WAR-built portal on ECS can push its tag only once; a re-run fails at `docker push`.
- **Temp WAR file and build-context dir are deleted in `finally`** (`buildAndPushImage`) — preserve this cleanup when editing.

## Gotcha

- `EcsEnvironmentDescriptor.getType()` returns `type.getShortName()`, **not** the enum name. Use `getEnvironmentType()` to get the `EnvironmentType` enum. Do not "fix" `getType()` to return the enum name — templates depend on the short name.
