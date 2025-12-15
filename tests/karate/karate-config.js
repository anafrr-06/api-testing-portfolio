function fn() {
  var env = karate.env || 'local';
  karate.log('karate.env =', env);

  var config = {
    baseUrl: 'http://localhost:3000/api',
    adminEmail: 'admin@test.com',
    adminPassword: 'admin123',
    userEmail: 'user@test.com',
    userPassword: 'user123'
  };

  if (env === 'docker') {
    config.baseUrl = 'http://api:3000/api';
  }

  if (env === 'ci') {
    config.baseUrl = 'http://localhost:3000/api';
  }

  // Global timeout
  karate.configure('connectTimeout', 5000);
  karate.configure('readTimeout', 5000);

  return config;
}
