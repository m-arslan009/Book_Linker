# BookLinker Backend

## Setup Instructions

### Environment Variables

This application requires API keys to be configured. For security reasons, these are not included in the repository.

1. Copy the example secrets file:
   ```bash
   cp src/main/resources/application-secrets.properties.example src/main/resources/application-secrets.properties
   ```

2. Edit `src/main/resources/application-secrets.properties` and add your actual API keys:
   ```properties
   imgbb.api.key=your_actual_imgbb_api_key
   stripe.api.key=your_actual_stripe_api_key
   stripe.webhook.secret=your_actual_stripe_webhook_secret
   ```

3. **IMPORTANT**: Never commit the `application-secrets.properties` file to version control. It's already included in `.gitignore`.

### Running the Application

After configuring your environment variables, you can run the application using Maven:

```bash
./mvnw spring-boot:run
```

Or on Windows:

```bash
mvnw.cmd spring-boot:run
```

The backend will start on port 8081.
